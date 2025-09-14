package graphmind.persistence.repository;

import com.graphmind.persistence.entity.VectorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VectorRepository extends JpaRepository<VectorEntity, String> {
    
    List<VectorEntity> findByDocumentId(String documentId);
    
    @Query(value = "SELECT * FROM vectors ORDER BY embedding <-> CAST(:embedding AS vector) LIMIT :limit", 
           nativeQuery = true)
    List<VectorEntity> findSimilar(String embedding, int limit);
    
    void deleteByDocumentId(String documentId);
}