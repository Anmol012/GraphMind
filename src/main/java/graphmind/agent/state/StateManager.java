package graphmind.agent.state;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class StateManager {
    
    private final RedisTemplate<String, ExecutionState> redisTemplate;
    private static final String STATE_PREFIX = "execution:state:";
    private static final Duration STATE_TTL = Duration.ofHours(24);
    
    public void saveState(ExecutionState state) {
        String key = STATE_PREFIX + state.getExecutionId();
        redisTemplate.opsForValue().set(key, state, STATE_TTL);
        log.debug("Saved state for execution: {}", state.getExecutionId());
    }
    
    public ExecutionState getState(String executionId) {
        String key = STATE_PREFIX + executionId;
        ExecutionState state = redisTemplate.opsForValue().get(key);
        
        if (state == null) {
            log.warn("State not found for execution: {}", executionId);
        }
        
        return state;
    }
    
    public void deleteState(String executionId) {
        String key = STATE_PREFIX + executionId;
        redisTemplate.delete(key);
        log.debug("Deleted state for execution: {}", executionId);
    }
}