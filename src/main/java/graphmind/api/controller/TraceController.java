package graphmind.api.controller;

import com.graphmind.observability.trace.ExecutionTrace;
import com.graphmind.observability.trace.TraceCollector;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class TraceController {
    
    private final TraceCollector traceCollector;
    
    @GetMapping("/trace/{executionId}")
    public ResponseEntity<ExecutionTrace> getTrace(@PathVariable String executionId) {
        log.debug("Fetching trace for execution: {}", executionId);
        
        ExecutionTrace trace = traceCollector.getTrace(executionId);
        
        if (trace == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(trace);
    }
    
    @GetMapping("/trace/{executionId}/summary")
    public ResponseEntity<TraceSummary> getTraceSummary(@PathVariable String executionId) {
        log.debug("Fetching trace summary for execution: {}", executionId);
        
        ExecutionTrace trace = traceCollector.getTrace(executionId);
        
        if (trace == null) {
            return ResponseEntity.notFound().build();
        }
        
        TraceSummary summary = TraceSummary.builder()
            .executionId(executionId)
            .totalNodes(trace.getNodeExecutions().size())
            .totalTools(trace.getToolCalls().size())
            .totalLatencyMs(trace.getTotalDurationMs())
            .status(trace.getStatus())
            .build();
        
        return ResponseEntity.ok(summary);
    }
    
    @lombok.Builder
    @lombok.Data
    private static class TraceSummary {
        private String executionId;
        private int totalNodes;
        private int totalTools;
        private long totalLatencyMs;
        private String status;
    }
}