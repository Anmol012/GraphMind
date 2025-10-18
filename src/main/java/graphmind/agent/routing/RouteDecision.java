package graphmind.agent.routing;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class RouteDecision {
    private String nextNode;
    private String reason;
    private boolean needsRetry;
    private String retryNode;
}