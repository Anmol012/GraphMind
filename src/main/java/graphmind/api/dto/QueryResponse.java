package graphmind.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class QueryResponse {
    private String executionId;
    private String query;
    private String answer;
    private java.util.List<String> citations;
    private String status;
    private Integer retrievedChunks;
    private Integer toolInvocations;
    private Integer retryCount;
    private Long executionTimeMs;
}