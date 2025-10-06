package com.graphmind.agent.core;

import com.graphmind.agent.state.ExecutionState;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class AgentExecutor {
    
    private final AgentGraph agentGraph;
    
    public CompletableFuture<ExecutionState> executeAsync(ExecutionState state) {
        log.info("Starting async execution for: {}", state.getExecutionId());
        return agentGraph.execute(state);
    }
    
    public ExecutionState executeSync(ExecutionState state) {
        log.info("Starting sync execution for: {}", state.getExecutionId());
        return agentGraph.execute(state).join();
    }
}

