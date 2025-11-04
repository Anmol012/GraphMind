package graphmind.api.controller;

import com.graphmind.agent.core.AgentGraph;
import com.graphmind.agent.state.ExecutionState;
import com.graphmind.agent.state.StateManager;
import com.graphmind.api.dto.QueryRequest;
import com.graphmind.api.dto.QueryResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class QueryController {
    
    private final AgentGraph agentGraph;
    private final StateManager stateManager;
    
    @PostMapping("/query")
    public CompletableFuture<ResponseEntity<QueryResponse>> query(@RequestBody QueryRequest request) {
        log.info("Received query: {}", request.getQuery());
        
        String executionId = UUID.randomUUID().toString();
        
        ExecutionState state = ExecutionState.builder()
            .executionId(executionId)
            .userId(request.getUserId())
            .query(request.getQuery())
            .status(ExecutionState.ExecutionStatus.PENDING)
            .currentNode("start")
            .retryCount(0)
            .maxRetries(request.getMaxRetries() != null ? request.getMaxRetries() : 3)
            .startTime(Instant.now())
            .build();
        
        return agentGraph.execute(state)
            .thenApply(completedState -> {
                QueryResponse response = QueryResponse.builder()
                    .executionId(completedState.getExecutionId())
                    .query(completedState.getQuery())
                    .answer(completedState.getFinalAnswer())
                    .citations(completedState.getCitations())
                    .status(completedState.getStatus().name())
                    .retrievedChunks(completedState.getRetrievedChunks().size())
                    .toolInvocations(completedState.getToolInvocations().size())
                    .retryCount(completedState.getRetryCount())
                    .executionTimeMs(calculateExecutionTime(completedState))
                    .build();
                
                return ResponseEntity.ok(response);
            })
            .exceptionally(ex -> {
                log.error("Query execution failed", ex);
                
                QueryResponse errorResponse = QueryResponse.builder()
                    .executionId(executionId)
                    .query(request.getQuery())
                    .answer("An error occurred processing your query")
                    .status("FAILED")
                    .build();
                
                return ResponseEntity.internalServerError().body(errorResponse);
            });
    }
    
    @GetMapping("/query/{executionId}/status")
    public ResponseEntity<ExecutionState> getStatus(@PathVariable String executionId) {
        log.debug("Fetching status for execution: {}", executionId);
        
        ExecutionState state = stateManager.getState(executionId);
        
        if (state == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(state);
    }
    
    private long calculateExecutionTime(ExecutionState state) {
        if (state.getStartTime() != null && state.getEndTime() != null) {
            return state.getEndTime().toEpochMilli() - state.getStartTime().toEpochMilli();
        }
        return 0;
    }
}