package com.branch.messaging.service;

import com.branch.messaging.dto.UrgencyBreakdown;
import com.branch.messaging.entity.Message;
import com.branch.messaging.repository.MessageRepository;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class CsvImportService {
    
    @Autowired
    private MessageRepository messageRepository;
    
    @Autowired
    private UrgencyDetectionService urgencyDetectionService;
    
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    @Transactional
    public int importMessagesFromCsv(String csvFilePath) throws IOException, CsvException {
        List<Message> messages = new ArrayList<>();
        
        try (CSVReader reader = new CSVReader(new FileReader(csvFilePath))) {
            List<String[]> records = reader.readAll();
            
            // Skip header row
            for (int i = 1; i < records.size(); i++) {
                String[] record = records.get(i);
                if (record.length >= 3) {
                    try {
                        Long userId = Long.parseLong(record[0].trim());
                        LocalDateTime timestamp = LocalDateTime.parse(record[1].trim(), FORMATTER);
                        String messageBody = record[2].trim();
                        
                        // Check if message already exists
                        boolean exists = messageRepository.findByUserIdOrderByTimestampDesc(userId)
                            .stream()
                            .anyMatch(m -> m.getMessageBody().equals(messageBody) && 
                                         m.getTimestamp().equals(timestamp));
                        
                        if (!exists) {
                            Message message = new Message();
                            message.setUserId(userId);
                            message.setMessageBody(messageBody);
                            message.setTimestamp(timestamp);
                            
                            // Check for follow-up (message within 2 hours from same user)
                            boolean isFollowUp = checkFollowUp(userId, timestamp);
                            
                            // Calculate urgency with breakdown
                            UrgencyBreakdown breakdown = urgencyDetectionService.calculateUrgencyWithBreakdown(messageBody, isFollowUp);
                            message.setUrgencyScore(breakdown.getFinalScore());
                            message.setIsUrgent(breakdown.getFinalScore() >= 2.5);
                            message.setUrgencyBreakdown(urgencyDetectionService.getBreakdownAsJson(breakdown));
                            
                            messages.add(message);
                        }
                    } catch (Exception e) {
                        System.err.println("Error parsing record " + i + ": " + e.getMessage());
                    }
                }
            }
        }
        
        if (!messages.isEmpty()) {
            messageRepository.saveAll(messages);
        }
        
        if (!messages.isEmpty()) {
            messageRepository.saveAll(messages);
        }
        
        return messages.size();
    }
    
    private boolean checkFollowUp(Long userId, LocalDateTime currentTime) {
        List<Message> recentMessages = messageRepository.findByUserIdOrderByTimestampDesc(userId);
        if (recentMessages.isEmpty()) {
            return false;
        }
        
        LocalDateTime twoHoursAgo = currentTime.minusHours(2);
        // Check if there's a message from this user in the last 2 hours (before current message)
        return recentMessages.stream()
            .anyMatch(m -> m.getTimestamp().isAfter(twoHoursAgo) && 
                          m.getTimestamp().isBefore(currentTime));
    }
}

