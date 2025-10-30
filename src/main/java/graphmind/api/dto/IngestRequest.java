package graphmind.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class IngestRequest {
    private String fileName;
    private Integer chunkSize;
    private Integer overlap;
}