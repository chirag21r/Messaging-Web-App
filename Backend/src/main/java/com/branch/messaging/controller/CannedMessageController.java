package com.branch.messaging.controller;

import com.branch.messaging.entity.CannedMessage;
import com.branch.messaging.service.CannedMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/canned-messages")
@CrossOrigin(origins = "*")
public class CannedMessageController {
    
    @Autowired
    private CannedMessageService cannedMessageService;
    
    @GetMapping
    public ResponseEntity<List<CannedMessage>> getAllCannedMessages() {
        return ResponseEntity.ok(cannedMessageService.getAllCannedMessages());
    }
    
    @GetMapping("/category/{category}")
    public ResponseEntity<List<CannedMessage>> getCannedMessagesByCategory(@PathVariable String category) {
        return ResponseEntity.ok(cannedMessageService.getCannedMessagesByCategory(category));
    }
    
    @PostMapping
    public ResponseEntity<CannedMessage> createCannedMessage(@RequestBody CannedMessage cannedMessage) {
        return ResponseEntity.ok(cannedMessageService.createCannedMessage(cannedMessage));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<CannedMessage> updateCannedMessage(
            @PathVariable Long id,
            @RequestBody CannedMessage cannedMessage) {
        return ResponseEntity.ok(cannedMessageService.updateCannedMessage(id, cannedMessage));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCannedMessage(@PathVariable Long id) {
        cannedMessageService.deleteCannedMessage(id);
        return ResponseEntity.noContent().build();
    }
}

