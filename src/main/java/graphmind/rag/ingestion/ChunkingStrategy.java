package com.graphmind.rag.ingestion;

import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ChunkingStrategy {
    
    public List<TextSegment> chunk(String text, int chunkSize, int overlap) {
        return DocumentSplitters.recursive(chunkSize, overlap)
            .split(dev.langchain4j.data.document.Document.from(text));
    }
}