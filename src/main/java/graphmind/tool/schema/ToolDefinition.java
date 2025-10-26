package graphmind.tool.schema;

import lombok.Builder;
import lombok.Data;
import java.util.HashMap;
import java.util.Map;

@Data
@Builder
public class ToolDefinition {
    private String name;
    private String description;
    @Builder.Default
    private Map<String, ParameterSchema> parameters = new HashMap<>();
    
    public static class ToolDefinitionBuilder {
        public ToolDefinitionBuilder parameter(String name, String type, String description, boolean required) {
            if (parameters == null) {
                parameters = new HashMap<>();
            }
            parameters.put(name, ParameterSchema.builder()
                .type(type)
                .description(description)
                .required(required)
                .build());
            return this;
        }
    }
    
    @Data
    @Builder
    public static class ParameterSchema {
        private String type;
        private String description;
        private boolean required;
    }
}