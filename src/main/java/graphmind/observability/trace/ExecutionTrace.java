package graphmind.observability.trace;

import lombok.Data;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class ExecutionTrace {
    private String executionId;
    private String query;
    private Instant startTime;
    private Instant endTime;
    private long totalDurationMs;
    private String status;
    private java.util.List<NodeExecution> nodeExecutions;
    private java.util.List<ToolCall> toolCalls;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NodeExecution {
        private String nodeName;
        private Instant timestamp;
        private Long durationMs;
        private String input;
        private String output;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ToolCall {
        private String toolName;
        private Map<String, Object> parameters;
        private Object result;
        private String error;
        private Boolean success;
        private Instant timestamp;
        private Long durationMs;
    }
}