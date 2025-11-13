package graphmind.observability.trace;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class TraceCollector {
    
    private final TraceRepository traceRepository;
    private final Map<String, ExecutionTrace> activeTraces = new ConcurrentHashMap<>();
    
    public void startTrace(String executionId, String query) {
        ExecutionTrace trace = ExecutionTrace.builder()
            .executionId(executionId)
            .query(query)
            .startTime(Instant.now())
            .nodeExecutions(new ArrayList<>())
            .toolCalls(new ArrayList<>())
            .status("RUNNING")
            .build();
        
        activeTraces.put(executionId, trace);
        log.debug("Started trace for execution: {}", executionId);
    }
    
    public void recordNode(String executionId, String nodeName) {
        ExecutionTrace trace = activeTraces.get(executionId);
        if (trace != null) {
            ExecutionTrace.NodeExecution node = ExecutionTrace.NodeExecution.builder()
                .nodeName(nodeName)
                .timestamp(Instant.now())
                .build();
            
            trace.getNodeExecutions().add(node);
        }
    }
    
    public void recordNodeLatency(String executionId, String nodeName, long latencyMs) {
        ExecutionTrace trace = activeTraces.get(executionId);
        if (trace != null) {
            List<ExecutionTrace.NodeExecution> nodes = trace.getNodeExecutions();
            for (int i = nodes.size() - 1; i >= 0; i--) {
                if (nodes.get(i).getNodeName().equals(nodeName)) {
                    nodes.get(i).setDurationMs(latencyMs);
                    break;
                }
            }
        }
    }
    
    public void recordInput(String executionId, String nodeName, String input) {
        ExecutionTrace trace = activeTraces.get(executionId);
        if (trace != null) {
            List<ExecutionTrace.NodeExecution> nodes = trace.getNodeExecutions();
            for (int i = nodes.size() - 1; i >= 0; i--) {
                if (nodes.get(i).getNodeName().equals(nodeName)) {
                    nodes.get(i).setInput(input);
                    break;
                }
            }
        }
    }
    
    public void recordOutput(String executionId, String nodeName, String output) {
        ExecutionTrace trace = activeTraces.get(executionId);
        if (trace != null) {
            List<ExecutionTrace.NodeExecution> nodes = trace.getNodeExecutions();
            for (int i = nodes.size() - 1; i >= 0; i--) {
                if (nodes.get(i).getNodeName().equals(nodeName)) {
                    nodes.get(i).setOutput(output);
                    break;
                }
            }
        }
    }
    
    public void recordToolCall(String executionId, String toolName, Map<String, Object> parameters) {
        ExecutionTrace trace = activeTraces.get(executionId);
        if (trace != null) {
            ExecutionTrace.ToolCall toolCall = ExecutionTrace.ToolCall.builder()
                .toolName(toolName)
                .parameters(parameters)
                .timestamp(Instant.now())
                .build();
            
            trace.getToolCalls().add(toolCall);
        }
    }
    
    public void recordToolResult(String executionId, String toolName, Object result, long durationMs) {
        ExecutionTrace trace = activeTraces.get(executionId);
        if (trace != null) {
            List<ExecutionTrace.ToolCall> toolCalls = trace.getToolCalls();
            for (int i = toolCalls.size() - 1; i >= 0; i--) {
                if (toolCalls.get(i).getToolName().equals(toolName)) {
                    toolCalls.get(i).setResult(result);
                    toolCalls.get(i).setDurationMs(durationMs);
                    toolCalls.get(i).setSuccess(true);
                    break;
                }
            }
        }
    }
    
    public void recordToolError(String executionId, String toolName, String error) {
        ExecutionTrace trace = activeTraces.get(executionId);
        if (trace != null) {
            List<ExecutionTrace.ToolCall> toolCalls = trace.getToolCalls();
            for (int i = toolCalls.size() - 1; i >= 0; i--) {
                if (toolCalls.get(i).getToolName().equals(toolName)) {
                    toolCalls.get(i).setError(error);
                    toolCalls.get(i).setSuccess(false);
                    break;
                }
            }
        }
    }
    
    public void endTrace(String executionId) {
        ExecutionTrace trace = activeTraces.get(executionId);
        if (trace != null) {
            trace.setEndTime(Instant.now());
            trace.setStatus("COMPLETED");
            
            long totalDuration = trace.getEndTime().toEpochMilli() - trace.getStartTime().toEpochMilli();
            trace.setTotalDurationMs(totalDuration);
            
            traceRepository.save(trace);
            activeTraces.remove(executionId);
            
            log.debug("Ended trace for execution: {} (duration: {}ms)", executionId, totalDuration);
        }
    }
    
    public ExecutionTrace getTrace(String executionId) {
        ExecutionTrace trace = activeTraces.get(executionId);
        if (trace == null) {
            trace = traceRepository.findById(executionId);
        }
        return trace;
    }
}