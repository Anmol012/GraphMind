package graphmind.agent.core;

import com.graphmind.agent.state.ExecutionState;

public interface Agent {
    ExecutionState execute(ExecutionState state);
}