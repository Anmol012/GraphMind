package graphmind.rag.embedding;

import com.graphmind.rag.model.Chunk;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.data.segment.TextSegment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmbeddingService {
    
    private final EmbeddingModel embeddingModel;
    
    private static final int BATCH_SIZE = 100;
    
    public List<float[]> embedChunks(List<Chunk> chunks) {
        log.info("Embedding {} chunks", chunks.size());
        
        List<float[]> embeddings = new ArrayList<>();
        
        for (int i = 0; i < chunks.size(); i += BATCH_SIZE) {
            int end = Math.min(i + BATCH_SIZE, chunks.size());
            List<Chunk> batch = chunks.subList(i, end);
            
            List<float[]> batchEmbeddings = embedBatch(batch);
            embeddings.addAll(batchEmbeddings);
            
            log.debug("Embedded batch {}/{}", (i / BATCH_SIZE) + 1, 
                    (chunks.size() + BATCH_SIZE - 1) / BATCH_SIZE);
        }
        
        log.info("Successfully embedded {} chunks", embeddings.size());
        
        return embeddings;
    }
    
    public float[] embedQuery(String query) {
        log.debug("Embedding query: {}", query.substring(0, Math.min(50, query.length())));
        
        Embedding embedding = embeddingModel.embed(query).content();
        
        return embedding.vector();
    }
    
    private List<float[]> embedBatch(List<Chunk> chunks) {
        List<TextSegment> segments = chunks.stream()
            .map(chunk -> TextSegment.from(chunk.getContent()))
            .collect(Collectors.toList());
        
        List<Embedding> embeddings = embeddingModel.embedAll(segments).content();
        
        return embeddings.stream()
            .map(Embedding::vector)
            .collect(Collectors.toList());
    }
}