package com.branch.messaging.repository;

import com.branch.messaging.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    
    List<Message> findByUserIdOrderByTimestampDesc(Long userId);
    
    Page<Message> findAllByOrderByTimestampDescUrgencyScoreDesc(Pageable pageable);
    
    Page<Message> findByIsUrgentTrueOrderByTimestampDescUrgencyScoreDesc(Pageable pageable);
    
    Page<Message> findByIsReadFalseOrderByTimestampDescUrgencyScoreDesc(Pageable pageable);
    
    Page<Message> findByIsReadFalseAndIsUrgentFalseOrderByTimestampDesc(Pageable pageable);
    
    @Query(value = "SELECT * FROM messages WHERE " +
           "(to_tsvector('english', COALESCE(message_body, '')) @@ plainto_tsquery('english', :query) OR " +
           "message_body ILIKE CONCAT('%', :query, '%') OR " +
           "CAST(user_id AS TEXT) ILIKE CONCAT('%', :query, '%')) " +
           "ORDER BY timestamp DESC, urgency_score DESC",
           countQuery = "SELECT COUNT(*) FROM messages WHERE " +
           "(to_tsvector('english', COALESCE(message_body, '')) @@ plainto_tsquery('english', :query) OR " +
           "message_body ILIKE CONCAT('%', :query, '%') OR " +
           "CAST(user_id AS TEXT) ILIKE CONCAT('%', :query, '%'))",
           nativeQuery = true)
    Page<Message> searchMessages(@Param("query") String query, Pageable pageable);
    
    @Query(value = "SELECT COUNT(*) FROM messages WHERE is_read = false", nativeQuery = true)
    Long countUnreadMessages();
    
    @Query(value = "SELECT COUNT(*) FROM messages WHERE is_urgent = true AND is_read = false", nativeQuery = true)
    Long countUnreadUrgentMessages();
    
    List<Message> findByTimestampBetween(LocalDateTime start, LocalDateTime end);
}

