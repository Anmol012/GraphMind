package graphmind.observability.trace;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;

@Slf4j
@Repository
@RequiredArgsConstructor
public class TraceRepository {
    
    private final RedisTemplate<String, ExecutionTrace> redisTemplate;
    private static final String TRACE_PREFIX = "execution:trace:";
    private static final Duration TRACE_TTL = Duration.ofDays(30);
    
    public void save(ExecutionTrace trace) {
        String key = TRACE_PREFIX + trace.getExecutionId();
        redisTemplate.opsForValue().set(key, trace, TRACE_TTL);
        log.debug("Saved trace for execution: {}", trace.getExecutionId());
    }
    
    public ExecutionTrace findById(String executionId) {
        String key = TRACE_PREFIX + executionId;
        return redisTemplate.opsForValue().get(key);
    }
}