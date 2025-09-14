package com.graphmind.persistence.repository;

import com.graphmind.persistence.entity.ExecutionStateEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface ExecutionStateRepository extends JpaRepository<ExecutionStateEntity, String> {
    
    List<ExecutionStateEntity> findByUserId(String userId);
    
    List<ExecutionStateEntity> findByStatus(ExecutionStateEntity.ExecutionStatus status);
    
    @Query("SELECT e FROM ExecutionStateEntity e WHERE e.startTime >= :since")
    List<ExecutionStateEntity> findRecentExecutions(Instant since);
    
    @Query("SELECT e FROM ExecutionStateEntity e WHERE e.userId = :userId AND e.startTime >= :since")
    List<ExecutionStateEntity> findUserExecutionsSince(String userId, Instant since);
}

