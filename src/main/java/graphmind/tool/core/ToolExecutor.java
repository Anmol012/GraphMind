package graphmind.tool.core;

import com.graphmind.agent.state.ExecutionState;
import com.graphmind.observability.trace.TraceCollector;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class ToolExecutor {
    
    private final ToolRegistry toolRegistry;
    private final TraceCollector traceCollector;
    
    public CompletableFuture<ToolResult> execute(
            String toolName,
            Map<String, Object> parameters,
            String executionId) {
        
        return CompletableFuture.supplyAsync(() -> {
            log.info("Executing tool: {} for execution: {}", toolName, executionId);
            
            traceCollector.recordToolCall(executionId, toolName, parameters);
            
            long startTime = System.currentTimeMillis();
            
            try {
                Tool tool = toolRegistry.getTool(toolName);
                
                if (tool == null) {
                    throw new IllegalArgumentException("Tool not found: " + toolName);
                }
                
                Object result = tool.execute(parameters);
                
                long duration = System.currentTimeMillis() - startTime;
                
                traceCollector.recordToolResult(executionId, toolName, result, duration);
                
                log.info("Tool {} executed successfully in {}ms", toolName, duration);
                
                return ToolResult.builder()
                    .toolName(toolName)
                    .success(true)
                    .result(result)
                    .executionTimeMs(duration)
                    .timestamp(Instant.now())
                    .build();
                    
            } catch (Exception e) {
                long duration = System.currentTimeMillis() - startTime;
                
                log.error("Tool {} execution failed", toolName, e);
                
                traceCollector.recordToolError(executionId, toolName, e.getMessage());
                
                return ToolResult.builder()
                    .toolName(toolName)
                    .success(false)
                    .error(e.getMessage())
                    .executionTimeMs(duration)
                    .timestamp(Instant.now())
                    .build();
            }
        });
    }
    
    public ExecutionState.ToolInvocation executeAndRecord(
            String toolName,
            Map<String, Object> parameters,
            ExecutionState state) {
        
        ToolResult result = execute(toolName, parameters, state.getExecutionId()).join();
        
        ExecutionState.ToolInvocation invocation = ExecutionState.ToolInvocation.builder()
            .toolName(toolName)
            .parameters(parameters)
            .result(result.getResult())
            .success(result.isSuccess())
            .error(result.getError())
            .timestamp(result.getTimestamp())
            .build();
        
        state.addToolInvocation(invocation);
        
        return invocation;
    }
    
    @lombok.Builder
    @lombok.Data
    public static class ToolResult {
        private String toolName;
        private boolean success;
        private Object result;
        private String error;
        private long executionTimeMs;
        private Instant timestamp;
    }
}