package graphmind.agent.nodes;

import dev.langchain4j.model.chat.ChatLanguageModel;
import graphmind.agent.core.Agent;
import graphmind.agent.state.ExecutionState;
import graphmind.observability.trace.TraceCollector;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class PlannerAgent implements Agent {
    
    private final ChatLanguageModel chatModel;
    private final TraceCollector traceCollector;
    
    private static final String PLANNER_PROMPT = """
        You are a planning agent. Analyze the user query and break it down into actionable sub-tasks.
        
        Determine:
        1. Does this query require retrieving information from documents? (YES/NO)
        2. Does this query require calling external tools or APIs? (YES/NO)
        3. Can this be answered with direct reasoning? (YES/NO)
        
        Break down the query into 2-5 specific sub-tasks if needed.
        
        User Query: %s
        
        Respond in this format:
        NEEDS_RETRIEVAL: [YES/NO]
        NEEDS_TOOLS: [YES/NO]
        DIRECT_REASONING: [YES/NO]
        SUB_TASKS:
        - [task 1]
        - [task 2]
        - [task 3]
        """;
    
    @Override
    public ExecutionState execute(ExecutionState state) {
        log.info("Planner analyzing query: {}", state.getQuery());
        
        String prompt = String.format(PLANNER_PROMPT, state.getQuery());
        
        traceCollector.recordInput(state.getExecutionId(), "planner", prompt);
        
        String response = chatModel.generate(prompt);
        
        traceCollector.recordOutput(state.getExecutionId(), "planner", response);
        
        parseAndUpdateState(state, response);
        
        log.info("Planning complete. Needs retrieval: {}, Sub-tasks: {}", 
                state.isNeedsRetrieval(), state.getSubTasks().size());
        
        return state;
    }
    
    private void parseAndUpdateState(ExecutionState state, String response) {
        String[] lines = response.split("\n");
        
        for (String line : lines) {
            if (line.startsWith("NEEDS_RETRIEVAL:")) {
                state.setNeedsRetrieval(line.contains("YES"));
            } else if (line.startsWith("NEEDS_TOOLS:")) {
                boolean needsTools = line.contains("YES");
                state.getMetadata().put("needs_tools", String.valueOf(needsTools));
            } else if (line.startsWith("-")) {
                String task = line.substring(1).trim();
                if (!task.isEmpty()) {
                    state.addSubTask(task);
                }
            }
        }
        
        if (state.getSubTasks().isEmpty()) {
            state.addSubTask(state.getQuery());
        }
        
        state.getContext().put("planner_response", response);
    }
}