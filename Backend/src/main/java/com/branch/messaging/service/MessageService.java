package com.branch.messaging.service;

import com.branch.messaging.dto.UrgencyBreakdown;
import com.branch.messaging.entity.Customer;
import com.branch.messaging.entity.Message;
import com.branch.messaging.repository.CustomerRepository;
import com.branch.messaging.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class MessageService {
    
    @Autowired
    private MessageRepository messageRepository;
    
    @Autowired
    private CustomerRepository customerRepository;
    
    @Autowired
    private UrgencyDetectionService urgencyDetectionService;
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    public Page<Message> getAllMessages(Pageable pageable) {
        return messageRepository.findAllByOrderByTimestampDescUrgencyScoreDesc(pageable);
    }
    
    public Page<Message> getUrgentMessages(Pageable pageable) {
        return messageRepository.findByIsUrgentTrueOrderByTimestampDescUrgencyScoreDesc(pageable);
    }
    
    public Page<Message> getUnreadMessages(Pageable pageable) {
        // Return only unread messages that are NOT urgent
        return messageRepository.findByIsReadFalseAndIsUrgentFalseOrderByTimestampDesc(pageable);
    }
    
    public Page<Message> getAllUnreadMessages(Pageable pageable) {
        // Return all unread messages (including urgent) - used for stats
        return messageRepository.findByIsReadFalseOrderByTimestampDescUrgencyScoreDesc(pageable);
    }
    
    public Page<Message> searchMessages(String query, Pageable pageable) {
        if (query == null || query.trim().isEmpty()) {
            // Return empty page if query is empty
            return Page.empty(pageable);
        }
        // Clean and escape query for safety
        String cleanQuery = query.trim().replaceAll("'", "''"); // Escape single quotes for SQL
        return messageRepository.searchMessages(cleanQuery, pageable);
    }
    
    public Optional<Message> getMessageById(Long id) {
        return messageRepository.findById(id);
    }
    
    public List<Message> getMessagesByUserId(Long userId) {
        return messageRepository.findByUserIdOrderByTimestampDesc(userId);
    }
    
    @Transactional
    public Message createMessage(Long userId, String messageBody) {
        Message message = new Message();
        message.setUserId(userId);
        message.setMessageBody(messageBody);
        message.setTimestamp(LocalDateTime.now());
        
        // Check for follow-up (message within 2 hours from same user)
        boolean isFollowUp = checkFollowUp(userId, message.getTimestamp());
        
        // Calculate urgency with breakdown
        UrgencyBreakdown breakdown = urgencyDetectionService.calculateUrgencyWithBreakdown(messageBody, isFollowUp);
        message.setUrgencyScore(breakdown.getFinalScore());
        message.setIsUrgent(breakdown.getFinalScore() >= 2.5);
        message.setUrgencyBreakdown(urgencyDetectionService.getBreakdownAsJson(breakdown));
        
        Message savedMessage = messageRepository.save(message);
        
        // Update or create customer
        updateCustomerInfo(userId);
        
        // Notify via WebSocket
        messagingTemplate.convertAndSend("/topic/messages", savedMessage);
        
        return savedMessage;
    }
    
    private boolean checkFollowUp(Long userId, LocalDateTime currentTime) {
        LocalDateTime twoHoursAgo = currentTime.minusHours(2);
        List<Message> recentMessages = messageRepository.findByUserIdOrderByTimestampDesc(userId);
        
        // Check if there's a message from this user in the last 2 hours
        return recentMessages.stream()
            .anyMatch(m -> m.getTimestamp().isAfter(twoHoursAgo) && 
                          m.getTimestamp().isBefore(currentTime));
    }
    
    @Transactional
    public Message respondToMessage(Long messageId, String response, String agentName) {
        Optional<Message> messageOpt = messageRepository.findById(messageId);
        if (messageOpt.isEmpty()) {
            throw new RuntimeException("Message not found");
        }
        
        Message message = messageOpt.get();
        message.setResponse(response);
        message.setRespondedBy(agentName);
        message.setRespondedAt(LocalDateTime.now());
        message.setIsRead(true);
        
        Message savedMessage = messageRepository.save(message);
        
        // Update customer response count
        Optional<Customer> customerOpt = customerRepository.findByUserId(message.getUserId());
        if (customerOpt.isPresent()) {
            Customer customer = customerOpt.get();
            customer.setTotalResponses(customer.getTotalResponses() + 1);
            customerRepository.save(customer);
        }
        
        // Notify via WebSocket
        messagingTemplate.convertAndSend("/topic/messages", savedMessage);
        
        return savedMessage;
    }
    
    @Transactional
    public Message markAsRead(Long messageId) {
        Optional<Message> messageOpt = messageRepository.findById(messageId);
        if (messageOpt.isEmpty()) {
            throw new RuntimeException("Message not found");
        }
        
        Message message = messageOpt.get();
        message.setIsRead(true);
        return messageRepository.save(message);
    }
    
    private void updateCustomerInfo(Long userId) {
        Optional<Customer> customerOpt = customerRepository.findByUserId(userId);
        Customer customer;
        
        if (customerOpt.isPresent()) {
            customer = customerOpt.get();
            customer.setTotalMessages(customer.getTotalMessages() + 1);
        } else {
            customer = new Customer();
            customer.setUserId(userId);
            customer.setTotalMessages(1);
            customer.setTotalResponses(0);
            // Generate some mock external/internal info
            customer.setExternalProfile("Customer since " + LocalDateTime.now().getYear());
            customer.setInternalInfo("Active user");
        }
        
        customerRepository.save(customer);
    }
    
    public Long getUnreadCount() {
        return messageRepository.countUnreadMessages();
    }
    
    public Long getUnreadUrgentCount() {
        return messageRepository.countUnreadUrgentMessages();
    }
}

