package com.branch.messaging.service;

import com.branch.messaging.entity.CannedMessage;
import com.branch.messaging.repository.CannedMessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CannedMessageService {
    
    @Autowired
    private CannedMessageRepository cannedMessageRepository;
    
    public List<CannedMessage> getAllCannedMessages() {
        return cannedMessageRepository.findAll();
    }
    
    public List<CannedMessage> getCannedMessagesByCategory(String category) {
        return cannedMessageRepository.findByCategory(category);
    }
    
    public CannedMessage createCannedMessage(CannedMessage cannedMessage) {
        return cannedMessageRepository.save(cannedMessage);
    }
    
    public CannedMessage updateCannedMessage(Long id, CannedMessage cannedMessage) {
        cannedMessage.setId(id);
        return cannedMessageRepository.save(cannedMessage);
    }
    
    public void deleteCannedMessage(Long id) {
        cannedMessageRepository.deleteById(id);
    }
}

