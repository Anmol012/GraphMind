package graphmind.agent.routing;

import com.graphmind.agent.state.ExecutionState;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ConditionalRouter {
    
    private static final String NODE_RETRIEVER = "retriever";
    private static final String NODE_VALIDATOR = "validator";
    private static final String NODE_PLANNER = "planner";
    private static final String NODE_END = "end";
    
    public RouteDecision routeAfterPlanner(ExecutionState state) {
        if (state.isNeedsRetrieval()) {
            log.debug("Routing to retriever after planner");
            return RouteDecision.builder()
                .nextNode(NODE_RETRIEVER)
                .reason("Query requires document retrieval")
                .build();
        }
        
        log.debug("Routing to end after planner (no retrieval needed)");
        return RouteDecision.builder()
            .nextNode(NODE_END)
            .reason("Direct reasoning sufficient")
            .build();
    }
    
    public RouteDecision routeAfterRetriever(ExecutionState state) {
        if (state.getRetrievedChunks().isEmpty()) {
            log.warn("No chunks retrieved, ending execution");
            return RouteDecision.builder()
                .nextNode(NODE_END)
                .reason("No relevant documents found")
                .build();
        }
        
        log.debug("Routing to validator after retriever");
        return RouteDecision.builder()
            .nextNode(NODE_VALIDATOR)
            .reason("Retrieved chunks need validation")
            .build();
    }
    
    public RouteDecision routeAfterValidator(ExecutionState state) {
        if (!state.isNeedsValidation() && state.isRequiresReplan() && state.canRetry()) {
            log.debug("Validation failed, routing back to planner for replan");
            return RouteDecision.builder()
                .nextNode(NODE_PLANNER)
                .needsRetry(true)
                .retryNode(NODE_PLANNER)
                .reason("Validation failed, replanning required")
                .build();
        }
        
        if (!state.isNeedsValidation() && !state.isRequiresReplan() && state.canRetry()) {
            log.debug("Validation failed, routing back to retriever");
            return RouteDecision.builder()
                .nextNode(NODE_RETRIEVER)
                .needsRetry(true)
                .retryNode(NODE_RETRIEVER)
                .reason("Validation failed, re-retrieval required")
                .build();
        }
        
        log.debug("Validation passed or max retries reached, ending execution");
        return RouteDecision.builder()
            .nextNode(NODE_END)
            .reason("Validation passed or max retries reached")
            .build();
    }
}