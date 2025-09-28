package graphmind.rag.ingestion;

import com.graphmind.rag.model.Chunk;
import com.graphmind.rag.model.Document;
import dev.langchain4j.data.document.DocumentParser;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentProcessor {
    
    private final ChunkingStrategy chunkingStrategy;
    private final MetadataEnricher metadataEnricher;
    
    private static final int DEFAULT_CHUNK_SIZE = 512;
    private static final int DEFAULT_OVERLAP = 50;
    
    public Document processDocument(InputStream inputStream, String fileName, String fileType) {
        log.info("Processing document: {} of type: {}", fileName, fileType);
        
        DocumentParser parser = getParser(fileType);
        dev.langchain4j.data.document.Document langchainDoc = parser.parse(inputStream);
        
        Document document = Document.builder()
            .id(UUID.randomUUID().toString())
            .fileName(fileName)
            .fileType(fileType)
            .content(langchainDoc.text())
            .timestamp(Instant.now())
            .metadata(new HashMap<>())
            .build();
        
        metadataEnricher.enrich(document);
        
        log.info("Document processed: {} with {} characters", fileName, document.getContent().length());
        
        return document;
    }
    
    public List<Chunk> chunkDocument(Document document, int chunkSize, int overlap) {
        log.info("Chunking document: {} with chunk size: {}, overlap: {}", 
                document.getFileName(), chunkSize, overlap);
        
        List<TextSegment> segments = chunkingStrategy.chunk(
            document.getContent(),
            chunkSize > 0 ? chunkSize : DEFAULT_CHUNK_SIZE,
            overlap >= 0 ? overlap : DEFAULT_OVERLAP
        );
        
        List<Chunk> chunks = new ArrayList<>();
        
        for (int i = 0; i < segments.size(); i++) {
            TextSegment segment = segments.get(i);
            
            Map<String, Object> chunkMetadata = new HashMap<>(document.getMetadata());
            chunkMetadata.put("chunk_index", i);
            chunkMetadata.put("total_chunks", segments.size());
            chunkMetadata.put("document_id", document.getId());
            chunkMetadata.put("file_name", document.getFileName());
            
            Chunk chunk = Chunk.builder()
                .id(UUID.randomUUID().toString())
                .documentId(document.getId())
                .content(segment.text())
                .chunkIndex(i)
                .metadata(chunkMetadata)
                .timestamp(Instant.now())
                .build();
            
            chunks.add(chunk);
        }
        
        log.info("Created {} chunks from document: {}", chunks.size(), document.getFileName());
        
        return chunks;
    }
    
    private DocumentParser getParser(String fileType) {
        return switch (fileType.toLowerCase()) {
            case "pdf" -> new ApachePdfBoxDocumentParser();
            case "txt", "md", "markdown" -> new TextDocumentParser();
            default -> new TextDocumentParser();
        };
    }
}