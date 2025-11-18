package graphmind.api.exception;

class AgentExecutionException extends RuntimeException {
    public AgentExecutionException(String message) {
        super(message);
    }
    
    public AgentExecutionException(String message, Throwable cause) {
        super(message, cause);
    }
}