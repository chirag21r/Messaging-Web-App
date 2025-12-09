package com.branch.messaging.repository;

import com.branch.messaging.entity.CannedMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CannedMessageRepository extends JpaRepository<CannedMessage, Long> {
    List<CannedMessage> findByCategory(String category);
}

