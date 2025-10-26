package com.graphmind.tool.impl;

import com.graphmind.tool.core.Tool;
import com.graphmind.tool.schema.ToolDefinition;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component("customTool")
public class CustomTool implements Tool {
    
    @Override
    public String getName() {
        return "custom_business_logic";
    }
    
    @Override
    public String getDescription() {
        return "Executes custom business logic based on parameters";
    }
    
    @Override
    public ToolDefinition getDefinition() {
        return ToolDefinition.builder()
            .name(getName())
            .description(getDescription())
            .parameter("action", "string", "Action to perform", true)
            .parameter("data", "object", "Input data", false)
            .build();
    }
    
    @Override
    public Object execute(Map<String, Object> parameters) {
        String action = (String) parameters.get("action");
        Object data = parameters.get("data");
        
        log.info("Executing custom action: {}", action);
        
        return switch (action) {
            case "process_data" -> processData(data);
            case "validate" -> validateData(data);
            case "transform" -> transformData(data);
            default -> throw new IllegalArgumentException("Unknown action: " + action);
        };
    }
    
    private Object processData(Object data) {
        // Custom business logic for data processing
        log.debug("Processing data: {}", data);
        return Map.of("processed", true, "result", data);
    }
    
    private Object validateData(Object data) {
        // Custom validation logic
        log.debug("Validating data: {}", data);
        boolean isValid = data != null;
        return Map.of("valid", isValid, "data", data);
    }
    
    private Object transformData(Object data) {
        // Custom transformation logic
        log.debug("Transforming data: {}", data);
        return Map.of("transformed", true, "output", data);
    }
}