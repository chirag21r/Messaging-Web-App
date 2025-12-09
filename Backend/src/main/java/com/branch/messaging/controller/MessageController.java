package com.branch.messaging.controller;

import com.branch.messaging.dto.DashboardStats;
import com.branch.messaging.dto.MessageRequest;
import com.branch.messaging.dto.ResponseRequest;
import com.branch.messaging.entity.Message;
import com.branch.messaging.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/messages")
@CrossOrigin(origins = "*")
public class MessageController {
    
    @Autowired
    private MessageService messageService;
    
    @GetMapping
    public ResponseEntity<Page<Message>> getAllMessages(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "timestamp") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(messageService.getAllMessages(pageable));
    }
    
    @GetMapping("/urgent")
    public ResponseEntity<Page<Message>> getUrgentMessages(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(messageService.getUrgentMessages(pageable));
    }
    
    @GetMapping("/unread")
    public ResponseEntity<Page<Message>> getUnreadMessages(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(messageService.getUnreadMessages(pageable));
    }
    
    @GetMapping("/search")
    public ResponseEntity<Page<Message>> searchMessages(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(messageService.searchMessages(query, pageable));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Message> getMessageById(@PathVariable Long id) {
        return messageService.getMessageById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<java.util.List<Message>> getMessagesByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(messageService.getMessagesByUserId(userId));
    }
    
    @PostMapping
    public ResponseEntity<Message> createMessage(@RequestBody MessageRequest request) {
        Message message = messageService.createMessage(request.getUserId(), request.getMessageBody());
        return ResponseEntity.ok(message);
    }
    
    @PostMapping("/{id}/respond")
    public ResponseEntity<Message> respondToMessage(
            @PathVariable Long id,
            @RequestBody ResponseRequest request) {
        try {
            Message message = messageService.respondToMessage(id, request.getResponse(), request.getAgentName());
            return ResponseEntity.ok(message);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PutMapping("/{id}/read")
    public ResponseEntity<Message> markAsRead(@PathVariable Long id) {
        try {
            Message message = messageService.markAsRead(id);
            return ResponseEntity.ok(message);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/stats")
    public ResponseEntity<DashboardStats> getDashboardStats() {
        Long totalMessages = messageService.getAllMessages(PageRequest.of(0, 1)).getTotalElements();
        Long unreadMessages = messageService.getUnreadCount();
        Long urgentMessages = messageService.getUrgentMessages(PageRequest.of(0, 1)).getTotalElements();
        Long unreadUrgentMessages = messageService.getUnreadUrgentCount();
        
        DashboardStats stats = new DashboardStats(totalMessages, unreadMessages, urgentMessages, unreadUrgentMessages);
        return ResponseEntity.ok(stats);
    }
}

