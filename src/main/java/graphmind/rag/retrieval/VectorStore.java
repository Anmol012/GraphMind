package graphmind.rag.retrieval;

import com.graphmind.rag.model.Chunk;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Component
public class VectorStore {
    
    private final Map<String, VectorEntry> vectors = new ConcurrentHashMap<>();
    
    public void store(String id, float[] embedding, String content, Map<String, Object> metadata) {
        VectorEntry entry = VectorEntry.builder()
            .id(id)
            .embedding(embedding)
            .content(content)
            .metadata(metadata)
            .build();
        
        vectors.put(id, entry);
        log.debug("Stored vector: {}", id);
    }
    
    public void storeBatch(List<Chunk> chunks, List<float[]> embeddings) {
        if (chunks.size() != embeddings.size()) {
            throw new IllegalArgumentException("Chunks and embeddings size mismatch");
        }
        
        for (int i = 0; i < chunks.size(); i++) {
            Chunk chunk = chunks.get(i);
            float[] embedding = embeddings.get(i);
            
            store(chunk.getId(), embedding, chunk.getContent(), chunk.getMetadata());
        }
        
        log.info("Stored {} vectors in batch", chunks.size());
    }
    
    public List<SimilaritySearch.SearchResult> search(float[] queryEmbedding, int topK, double minScore) {
        return vectors.values().stream()
            .map(entry -> {
                double score = SimilaritySearch.cosineSimilarity(queryEmbedding, entry.embedding);
                return new SimilaritySearch.SearchResult(
                    entry.id,
                    entry.content,
                    score,
                    entry.metadata
                );
            })
            .filter(result -> result.getScore() >= minScore)
            .sorted(Comparator.comparingDouble(SimilaritySearch.SearchResult::getScore).reversed())
            .limit(topK)
            .collect(Collectors.toList());
    }
    
    public List<SimilaritySearch.SearchResult> searchWithFilter(
            float[] queryEmbedding,
            int topK,
            double minScore,
            String metadataKey,
            String metadataValue) {
        
        return vectors.values().stream()
            .filter(entry -> {
                Object value = entry.metadata.get(metadataKey);
                return value != null && value.toString().equals(metadataValue);
            })
            .map(entry -> {
                double score = SimilaritySearch.cosineSimilarity(queryEmbedding, entry.embedding);
                return new SimilaritySearch.SearchResult(
                    entry.id,
                    entry.content,
                    score,
                    entry.metadata
                );
            })
            .filter(result -> result.getScore() >= minScore)
            .sorted(Comparator.comparingDouble(SimilaritySearch.SearchResult::getScore).reversed())
            .limit(topK)
            .collect(Collectors.toList());
    }
    
    public void delete(String id) {
        vectors.remove(id);
        log.debug("Deleted vector: {}", id);
    }
    
    public void clear() {
        vectors.clear();
        log.info("Cleared vector store");
    }
    
    public int size() {
        return vectors.size();
    }
    
    @lombok.Builder
    @lombok.Data
    private static class VectorEntry {
        private String id;
        private float[] embedding;
        private String content;
        private Map<String, Object> metadata;
    }
}