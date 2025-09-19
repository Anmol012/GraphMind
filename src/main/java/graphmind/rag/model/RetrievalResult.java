package graphmind.rag.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class RetrievalResult {
	private String content;
	private double score;
	private String source;
	private Integer page;
	private Map<String, Object> metadata;
}