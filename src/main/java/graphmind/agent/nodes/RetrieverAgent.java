package graphmind.agent.nodes;

import dev.langchain4j.model.chat.ChatLanguageModel;
import graphmind.agent.core.Agent;
import graphmind.agent.state.ExecutionState;
import graphmind.observability.trace.TraceCollector;
import graphmind.rag.model.RetrievalResult;
import graphmind.rag.retrieval.RetrievalService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class RetrieverAgent implements Agent {
    
    private final RetrievalService retrievalService;
    private final ChatLanguageModel chatModel;
    private final TraceCollector traceCollector;
    
    @Override
    public ExecutionState execute(ExecutionState state) {
        log.info("Retriever searching for: {}", state.getQuery());
        
        traceCollector.recordInput(state.getExecutionId(), "retriever", state.getQuery());
        
        List<RetrievalResult> results = retrievalService.retrieve(
            state.getQuery(),
            10,
            0.7
        );
        
        for (RetrievalResult result : results) {
            ExecutionState.RetrievalContext context = ExecutionState.RetrievalContext.builder()
                .content(result.getContent())
                .score(result.getScore())
                .source(result.getSource())
                .page(result.getPage())
                .metadata(result.getMetadata())
                .build();
            
            state.addRetrievedChunk(context);
            state.getCitations().add(formatCitation(result));
        }
        
        String retrievedContext = results.stream()
            .map(r -> String.format("[Source: %s] %s", r.getSource(), r.getContent()))
            .collect(Collectors.joining("\n\n"));
        
        state.getContext().put("retrieved_context", retrievedContext);
        
        traceCollector.recordOutput(state.getExecutionId(), "retriever", 
            String.format("Retrieved %d chunks", results.size()));
        
        String answer = generateAnswer(state, retrievedContext);
        state.setFinalAnswer(answer);
        
        log.info("Retrieved {} chunks for execution: {}", results.size(), state.getExecutionId());
        
        return state;
    }
    
    private String generateAnswer(ExecutionState state, String context) {
        String prompt = String.format("""
            Based on the following context, answer the user's query.
            
            Context:
            %s
            
            Query: %s
            
            Provide a comprehensive answer using only the information from the context.
            If the context doesn't contain enough information, say so.
            """, context, state.getQuery());
        
        return chatModel.generate(prompt);
    }
    
    private String formatCitation(RetrievalResult result) {
        if (result.getPage() != null) {
            return String.format("%s (page %d)", result.getSource(), result.getPage());
        }
        return result.getSource();
    }
}