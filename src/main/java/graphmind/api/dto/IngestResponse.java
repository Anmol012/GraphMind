package graphmind.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class IngestResponse {
    private String documentId;
    private String fileName;
    private Integer chunksCreated;
    private String status;
    private String message;
}