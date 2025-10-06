package graphmind.agent.core;

import dev.langchain4j.service.graph.Graph;
import dev.langchain4j.service.graph.GraphBuilder;
import dev.langchain4j.service.graph.Node;
import graphmind.agent.nodes.PlannerAgent;
import graphmind.agent.nodes.RetrieverAgent;
import graphmind.agent.nodes.ValidatorAgent;
import graphmind.agent.routing.ConditionalRouter;
import graphmind.agent.routing.RouteDecision;
import graphmind.agent.state.ExecutionState;
import graphmind.agent.state.StateManager;
import graphmind.observability.trace.TraceCollector;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class AgentGraph {
    
    private final PlannerAgent plannerAgent;
    private final RetrieverAgent retrieverAgent;
    private final ValidatorAgent validatorAgent;
    private final ConditionalRouter router;
    private final StateManager stateManager;
    private final TraceCollector traceCollector;
    
    private static final String NODE_START = "start";
    private static final String NODE_PLANNER = "planner";
    private static final String NODE_RETRIEVER = "retriever";
    private static final String NODE_VALIDATOR = "validator";
    private static final String NODE_END = "end";
    
    public CompletableFuture<ExecutionState> execute(ExecutionState state) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                state.setStatus(ExecutionState.ExecutionStatus.RUNNING);
                state.setStartTime(Instant.now());
                stateManager.saveState(state);
                
                traceCollector.startTrace(state.getExecutionId(), state.getQuery());
                
                ExecutionState result = executeGraph(state);
                
                result.setStatus(ExecutionState.ExecutionStatus.COMPLETED);
                result.setEndTime(Instant.now());
                stateManager.saveState(result);
                
                traceCollector.endTrace(result.getExecutionId());
                
                return result;
                
            } catch (Exception e) {
                log.error("Graph execution failed for {}", state.getExecutionId(), e);
                state.setStatus(ExecutionState.ExecutionStatus.FAILED);
                state.setEndTime(Instant.now());
                stateManager.saveState(state);
                throw new RuntimeException("Graph execution failed", e);
            }
        });
    }
    
    private ExecutionState executeGraph(ExecutionState state) {
        state.setCurrentNode(NODE_START);
        
        while (!NODE_END.equals(state.getCurrentNode())) {
            String currentNode = state.getCurrentNode();
            
            traceCollector.recordNode(state.getExecutionId(), currentNode);
            
            switch (currentNode) {
                case NODE_START:
                    state = transitionToPlanner(state);
                    break;
                    
                case NODE_PLANNER:
                    state = executePlanner(state);
                    break;
                    
                case NODE_RETRIEVER:
                    state = executeRetriever(state);
                    break;
                    
                case NODE_VALIDATOR:
                    state = executeValidator(state);
                    break;
                    
                default:
                    throw new IllegalStateException("Unknown node: " + currentNode);
            }
            
            stateManager.saveState(state);
        }
        
        return state;
    }
    
    private ExecutionState transitionToPlanner(ExecutionState state) {
        state.setNextNode(NODE_PLANNER);
        state.setCurrentNode(NODE_PLANNER);
        return state;
    }
    
    private ExecutionState executePlanner(ExecutionState state) {
        log.debug("Executing Planner for execution: {}", state.getExecutionId());
        
        long startTime = System.currentTimeMillis();
        state = plannerAgent.execute(state);
        long duration = System.currentTimeMillis() - startTime;
        
        traceCollector.recordNodeLatency(state.getExecutionId(), NODE_PLANNER, duration);
        
        RouteDecision decision = router.routeAfterPlanner(state);
        state.setNextNode(decision.getNextNode());
        state.setCurrentNode(decision.getNextNode());
        
        return state;
    }
    
    private ExecutionState executeRetriever(ExecutionState state) {
        log.debug("Executing Retriever for execution: {}", state.getExecutionId());
        
        long startTime = System.currentTimeMillis();
        state = retrieverAgent.execute(state);
        long duration = System.currentTimeMillis() - startTime;
        
        traceCollector.recordNodeLatency(state.getExecutionId(), NODE_RETRIEVER, duration);
        
        RouteDecision decision = router.routeAfterRetriever(state);
        state.setNextNode(decision.getNextNode());
        state.setCurrentNode(decision.getNextNode());
        
        return state;
    }
    
    private ExecutionState executeValidator(ExecutionState state) {
        log.debug("Executing Validator for execution: {}", state.getExecutionId());
        
        long startTime = System.currentTimeMillis();
        state = validatorAgent.execute(state);
        long duration = System.currentTimeMillis() - startTime;
        
        traceCollector.recordNodeLatency(state.getExecutionId(), NODE_VALIDATOR, duration);
        
        RouteDecision decision = router.routeAfterValidator(state);
        
        if (decision.needsRetry() && state.canRetry()) {
            state.incrementRetry();
            state.setNextNode(decision.getRetryNode());
            state.setCurrentNode(decision.getRetryNode());
        } else if (decision.needsRetry() && !state.canRetry()) {
            log.warn("Max retries reached for execution: {}", state.getExecutionId());
            state.setNextNode(NODE_END);
            state.setCurrentNode(NODE_END);
        } else {
            state.setNextNode(NODE_END);
            state.setCurrentNode(NODE_END);
        }
        
        return state;
    }
}