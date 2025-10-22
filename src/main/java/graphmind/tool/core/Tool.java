package graphmind.tool.core;

import com.graphmind.tool.schema.ToolDefinition;
import java.util.Map;

public interface Tool {
    String getName();
    String getDescription();
    ToolDefinition getDefinition();
    Object execute(Map<String, Object> parameters);
}
