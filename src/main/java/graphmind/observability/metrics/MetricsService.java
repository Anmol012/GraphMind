
// MetricsService.java
package graphmind.observability.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class MetricsService {
    
    private final MeterRegistry meterRegistry;
    
    public void recordExecutionTime(String component, long durationMs) {
        Timer.builder("graphmind.execution.time")
            .tag("component", component)
            .register(meterRegistry)
            .record(durationMs, TimeUnit.MILLISECONDS);
    }
    
    public void incrementExecutionCount(String status) {
        Counter.builder("graphmind.execution.count")
            .tag("status", status)
            .register(meterRegistry)
            .increment();
    }
    
    public void incrementToolCallCount(String toolName) {
        Counter.builder("graphmind.tool.calls")
            .tag("tool", toolName)
            .register(meterRegistry)
            .increment();
    }
    
    public void incrementRetrievalCount() {
        Counter.builder("graphmind.retrieval.count")
            .register(meterRegistry)
            .increment();
    }
    
    public void recordRetrievalResults(int count) {
        meterRegistry.gauge("graphmind.retrieval.results", count);
    }
    
    public void recordVectorStoreSize(int size) {
        meterRegistry.gauge("graphmind.vectorstore.size", size);
    }
}