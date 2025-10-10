package graphmind.agent.state;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExecutionState {
    
    private String executionId;
    private String userId;
    private String query;
    
    @Builder.Default
    private Map<String, Object> context = new HashMap<>();
    
    @Builder.Default
    private List<String> subTasks = new ArrayList<>();
    
    @Builder.Default
    private List<RetrievalContext> retrievedChunks = new ArrayList<>();
    
    @Builder.Default
    private List<ToolInvocation> toolInvocations = new ArrayList<>();
    
    private String currentNode;
    private String nextNode;
    
    private boolean needsRetrieval;
    private boolean needsValidation;
    private boolean requiresReplan;
    
    private int retryCount;
    private int maxRetries;
    
    private String finalAnswer;
    
    @Builder.Default
    private List<String> citations = new ArrayList<>();
    
    private ExecutionStatus status;
    
    private Instant startTime;
    private Instant endTime;
    
    @Builder.Default
    private Map<String, String> metadata = new HashMap<>();
    
    public void addRetrievedChunk(RetrievalContext chunk) {
        this.retrievedChunks.add(chunk);
    }
    
    public void addToolInvocation(ToolInvocation invocation) {
        this.toolInvocations.add(invocation);
    }
    
    public void addSubTask(String task) {
        this.subTasks.add(task);
    }
    
    public void incrementRetry() {
        this.retryCount++;
    }
    
    public boolean canRetry() {
        return retryCount < maxRetries;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RetrievalContext {
        private String content;
        private double score;
        private String source;
        private Integer page;
        private Map<String, Object> metadata;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ToolInvocation {
        private String toolName;
        private Map<String, Object> parameters;
        private Object result;
        private boolean success;
        private String error;
        private Instant timestamp;
    }
    
    public enum ExecutionStatus {
        PENDING,
        RUNNING,
        COMPLETED,
        FAILED,
        NEEDS_RETRY
    }
}