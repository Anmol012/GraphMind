package graphmind.config;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ActuatorConfig {
    
    @Bean
    public HealthIndicator vectorStoreHealthIndicator(
            com.graphmind.rag.retrieval.VectorStore vectorStore) {
        
        return () -> {
            try {
                int size = vectorStore.size();
                
                if (size >= 0) {
                    return Health.up()
                        .withDetail("vectorCount", size)
                        .withDetail("status", "operational")
                        .build();
                } else {
                    return Health.down()
                        .withDetail("status", "unavailable")
                        .build();
                }
            } catch (Exception e) {
                return Health.down()
                    .withDetail("error", e.getMessage())
                    .build();
            }
        };
    }
}