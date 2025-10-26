package graphmind.tool.impl;

import com.graphmind.tool.core.Tool;
import com.graphmind.tool.schema.ToolDefinition;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Slf4j
@Component("databaseTool")
@RequiredArgsConstructor
public class DatabaseTool implements Tool {
    
    private final JdbcTemplate jdbcTemplate;
    
    @Override
    public String getName() {
        return "database_query";
    }
    
    @Override
    public String getDescription() {
        return "Executes read-only SQL queries against the database";
    }
    
    @Override
    public ToolDefinition getDefinition() {
        return ToolDefinition.builder()
            .name(getName())
            .description(getDescription())
            .parameter("query", "string", "SQL SELECT query to execute", true)
            .parameter("limit", "integer", "Maximum number of rows to return", false)
            .build();
    }
    
    @Override
    public Object execute(Map<String, Object> parameters) {
        String query = (String) parameters.get("query");
        Integer limit = parameters.containsKey("limit") ? 
            (Integer) parameters.get("limit") : 100;
        
        if (!query.trim().toUpperCase().startsWith("SELECT")) {
            throw new IllegalArgumentException("Only SELECT queries are allowed");
        }
        
        log.info("Executing database query with limit: {}", limit);
        
        try {
            String limitedQuery = query + " LIMIT " + limit;
            List<Map<String, Object>> results = jdbcTemplate.queryForList(limitedQuery);
            
            return Map.of(
                "rowCount", results.size(),
                "rows", results
            );
            
        } catch (Exception e) {
            log.error("Database query failed", e);
            throw new RuntimeException("Database query failed: " + e.getMessage(), e);
        }
    }
}
