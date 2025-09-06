package graphmind.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ObservabilityConfig {
    
    @Bean
    public Timer agentExecutionTimer(MeterRegistry registry) {
        return Timer.builder("graphmind.agent.execution")
            .description("Time taken for agent execution")
            .tag("type", "workflow")
            .register(registry);
    }
    
    @Bean
    public Timer nodeExecutionTimer(MeterRegistry registry) {
        return Timer.builder("graphmind.node.execution")
            .description("Time taken for node execution")
            .register(registry);
    }
    
    @Bean
    public Timer toolExecutionTimer(MeterRegistry registry) {
        return Timer.builder("graphmind.tool.execution")
            .description("Time taken for tool execution")
            .register(registry);
    }
    
    @Bean
    public Timer retrievalTimer(MeterRegistry registry) {
        return Timer.builder("graphmind.retrieval")
            .description("Time taken for document retrieval")
            .register(registry);
    }
}
