package com.graphmind.tool.impl;

import com.graphmind.tool.core.Tool;
import com.graphmind.tool.schema.ToolDefinition;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Slf4j
@Component("restApiTool")
@RequiredArgsConstructor
public class RestApiTool implements Tool {
    
    private final RestTemplate restTemplate;
    
    @Override
    public String getName() {
        return "rest_api_call";
    }
    
    @Override
    public String getDescription() {
        return "Makes HTTP REST API calls to external services";
    }
    
    @Override
    public ToolDefinition getDefinition() {
        return ToolDefinition.builder()
            .name(getName())
            .description(getDescription())
            .parameter("url", "string", "The URL to call", true)
            .parameter("method", "string", "HTTP method (GET, POST, PUT, DELETE)", true)
            .parameter("headers", "object", "HTTP headers", false)
            .parameter("body", "object", "Request body", false)
            .build();
    }
    
    @Override
    public Object execute(Map<String, Object> parameters) {
        String url = (String) parameters.get("url");
        String method = (String) parameters.getOrDefault("method", "GET");
        
        @SuppressWarnings("unchecked")
        Map<String, String> headers = (Map<String, String>) parameters.get("headers");
        Object body = parameters.get("body");
        
        log.info("Making {} request to: {}", method, url);
        
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        
        if (headers != null) {
            headers.forEach(httpHeaders::add);
        }
        
        HttpEntity<Object> entity = new HttpEntity<>(body, httpHeaders);
        
        HttpMethod httpMethod = HttpMethod.valueOf(method.toUpperCase());
        
        try {
            ResponseEntity<String> response = restTemplate.exchange(
                url,
                httpMethod,
                entity,
                String.class
            );
            
            return Map.of(
                "status", response.getStatusCode().value(),
                "body", response.getBody(),
                "headers", response.getHeaders()
            );
            
        } catch (Exception e) {
            log.error("REST API call failed", e);
            throw new RuntimeException("REST API call failed: " + e.getMessage(), e);
        }
    }
}