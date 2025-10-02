package graphmind.rag.retrieval;

import com.graphmind.rag.embedding.EmbeddingService;
import com.graphmind.rag.model.RetrievalResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RetrievalService {
    
    private final VectorStore vectorStore;
    private final EmbeddingService embeddingService;
    
    public List<RetrievalResult> retrieve(String query, int topK, double minScore) {
        log.info("Retrieving documents for query: {} (topK: {}, minScore: {})", 
                query.substring(0, Math.min(50, query.length())), topK, minScore);
        
        float[] queryEmbedding = embeddingService.embedQuery(query);
        
        List<SimilaritySearch.SearchResult> searchResults = vectorStore.search(
            queryEmbedding,
            topK,
            minScore
        );
        
        List<RetrievalResult> results = searchResults.stream()
            .map(this::toRetrievalResult)
            .collect(Collectors.toList());
        
        log.info("Retrieved {} relevant documents", results.size());
        
        return results;
    }
    
    public List<RetrievalResult> retrieveWithFilter(
            String query, 
            int topK, 
            double minScore,
            String sourceFilter) {
        
        log.info("Retrieving documents with source filter: {}", sourceFilter);
        
        float[] queryEmbedding = embeddingService.embedQuery(query);
        
        List<SimilaritySearch.SearchResult> searchResults = vectorStore.searchWithFilter(
            queryEmbedding,
            topK,
            minScore,
            "source",
            sourceFilter
        );
        
        List<RetrievalResult> results = searchResults.stream()
            .map(this::toRetrievalResult)
            .collect(Collectors.toList());
        
        log.info("Retrieved {} filtered documents", results.size());
        
        return results;
    }
    
    private RetrievalResult toRetrievalResult(SimilaritySearch.SearchResult searchResult) {
        return RetrievalResult.builder()
            .content(searchResult.getContent())
            .score(searchResult.getScore())
            .source((String) searchResult.getMetadata().get("file_name"))
            .page((Integer) searchResult.getMetadata().get("page"))
            .metadata(searchResult.getMetadata())
            .build();
    }
}