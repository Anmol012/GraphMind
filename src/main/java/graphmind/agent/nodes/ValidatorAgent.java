package graphmind.agent.nodes;

import dev.langchain4j.model.chat.ChatLanguageModel;
import graphmind.agent.core.Agent;
import graphmind.agent.state.ExecutionState;
import graphmind.observability.trace.TraceCollector;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ValidatorAgent implements Agent {
    
    private final ChatLanguageModel chatModel;
    private final TraceCollector traceCollector;
    
    private static final String VALIDATION_PROMPT = """
        You are a validation agent. Verify if the answer is factually consistent with the provided context.
        
        Context:
        %s
        
        Answer:
        %s
        
        Query:
        %s
        
        Evaluate:
        1. Is the answer supported by the context?
        2. Are there any hallucinations or unsupported claims?
        3. Is the answer complete and addresses the query?
        
        Respond in this format:
        VALID: [YES/NO]
        CONFIDENCE: [0-100]
        ISSUES: [list any problems, or NONE]
        REQUIRES_REPLAN: [YES/NO]
        """;
    
    @Override
    public ExecutionState execute(ExecutionState state) {
        log.info("Validator checking answer for execution: {}", state.getExecutionId());
        
        String context = (String) state.getContext().getOrDefault("retrieved_context", "");
        String answer = state.getFinalAnswer();
        
        String prompt = String.format(VALIDATION_PROMPT, context, answer, state.getQuery());
        
        traceCollector.recordInput(state.getExecutionId(), "validator", prompt);
        
        String validationResponse = chatModel.generate(prompt);
        
        traceCollector.recordOutput(state.getExecutionId(), "validator", validationResponse);
        
        ValidationResult result = parseValidation(validationResponse);
        
        state.setNeedsValidation(result.isValid());
        state.setRequiresReplan(result.requiresReplan());
        state.getContext().put("validation_result", validationResponse);
        state.getContext().put("validation_confidence", result.confidence());
        
        if (!result.isValid() && result.requiresReplan()) {
            log.warn("Validation failed, replan required for execution: {}", state.getExecutionId());
        }
        
        log.info("Validation complete. Valid: {}, Confidence: {}", 
                result.isValid(), result.confidence());
        
        return state;
    }
    
    private ValidationResult parseValidation(String response) {
        boolean valid = response.contains("VALID: YES");
        boolean requiresReplan = response.contains("REQUIRES_REPLAN: YES");
        
        int confidence = 50;
        String[] lines = response.split("\n");
        for (String line : lines) {
            if (line.startsWith("CONFIDENCE:")) {
                try {
                    String confStr = line.substring(line.indexOf(":") + 1).trim();
                    confidence = Integer.parseInt(confStr);
                } catch (NumberFormatException e) {
                    log.warn("Failed to parse confidence value", e);
                }
            }
        }
        
        return new ValidationResult(valid, confidence, requiresReplan);
    }
    
    private record ValidationResult(boolean isValid, int confidence, boolean requiresReplan) {}
}