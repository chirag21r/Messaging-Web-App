package com.branch.messaging.service;

import com.branch.messaging.dto.UrgencyBreakdown;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;

@Service
public class UrgencyDetectionService {
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    // High urgency keywords - Loan approval, disbursement, critical issues
    private static final List<String> HIGH_URGENCY_KEYWORDS = Arrays.asList(
        "loan approval", "loan approved", "when will", "when can", "when do i get",
        "disbursement", "disburse", "disbursed", "when will my loan", "loan disbursed",
        "urgent", "urgently", "asap", "as soon as possible", "immediately", "right now",
        "rejected", "rejection", "denied", "why was", "why has", "application rejected",
        "batch number", "clearance", "crb", "credit report", "desperately need",
        "need money", "emergency", "critical", "important", "fast", "quickly",
        "not received", "didn't receive", "haven't received", "still waiting"
    );
    
    // Medium urgency keywords - Payment issues, deadlines
    private static final List<String> MEDIUM_URGENCY_KEYWORDS = Arrays.asList(
        "payment", "pay", "due date", "deadline", "late", "overdue", 
        "balance", "outstanding", "clear", "settle", "problem", "issue",
        "can't pay", "unable to pay", "payment failed", "payment issue",
        "when is payment", "payment date", "repay", "repayment"
    );
    
    // Low urgency keywords - General inquiries, updates
    private static final List<String> LOW_URGENCY_KEYWORDS = Arrays.asList(
        "update", "information", "account", "how to", "question", "query",
        "help", "assist", "explain", "tell me", "what is", "how do"
    );
    
    // Regex patterns for high-value detection
    private static final List<RegexRule> REGEX_RULES = Arrays.asList(
        new RegexRule("loan.*approv", 3.0, "Loan approval query"),
        new RegexRule("disburs.*not.*receiv|not.*receiv.*disburs|havent.*receiv.*loan|didnt.*receiv.*loan", 3.5, "Disbursement not received"),
        new RegexRule("payment.*fail|fail.*payment|unable.*pay|cant.*pay|payment.*error", 2.5, "Payment failed"),
        new RegexRule("\\burgent\\b|\\basap\\b|\\bimmediately\\b|right.*now|very.*urgent", 2.0, "Urgent words"),
        new RegexRule("still.*wait|any.*update|when.*will|no.*response|no.*reply", 2.0, "Follow-up phrases"),
        new RegexRule("not.*urgent|not.*important|no.*rush|take.*time", -1.0, "Negation handling"),
        new RegexRule("₹|\\$|\\d+.*rupee|\\d+.*dollar|amount.*\\d+|\\d+.*rs", 1.5, "Money detection")
    );
    
    private static class RegexRule {
        Pattern pattern;
        double score;
        String description;
        
        RegexRule(String regex, double score, String description) {
            this.pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
            this.score = score;
            this.description = description;
        }
    }
    
    public UrgencyBreakdown calculateUrgencyWithBreakdown(String messageBody, boolean isFollowUp) {
        if (messageBody == null || messageBody.trim().isEmpty()) {
            return new UrgencyBreakdown(
                Collections.emptyList(), Collections.emptyList(), false,
                0.0, 0.0, 0.0, 0.0, "Empty message"
            );
        }
        
        String lowerMessage = messageBody.toLowerCase();
        double keywordScore = 0.0;
        double regexScore = 0.0;
        double followUpScore = 0.0;
        
        List<String> matchedKeywords = new ArrayList<>();
        List<String> matchedRegex = new ArrayList<>();
        
        // 1. Keyword-based scoring
        int highUrgencyCount = 0;
        int mediumUrgencyCount = 0;
        
        // Check high urgency keywords
        for (String keyword : HIGH_URGENCY_KEYWORDS) {
            if (lowerMessage.contains(keyword)) {
                highUrgencyCount++;
                keywordScore += 3.0;
                matchedKeywords.add("HIGH: " + keyword);
                if (highUrgencyCount >= 2) break;
            }
        }
        
        // Check medium urgency keywords
        for (String keyword : MEDIUM_URGENCY_KEYWORDS) {
            if (lowerMessage.contains(keyword)) {
                mediumUrgencyCount++;
                keywordScore += 1.5;
                matchedKeywords.add("MEDIUM: " + keyword);
                if (mediumUrgencyCount >= 2) break;
            }
        }
        
        // Check low urgency keywords (only if no high/medium)
        if (highUrgencyCount == 0 && mediumUrgencyCount == 0) {
            for (String keyword : LOW_URGENCY_KEYWORDS) {
                if (lowerMessage.contains(keyword)) {
                    keywordScore += 0.5;
                    matchedKeywords.add("LOW: " + keyword);
                    break;
                }
            }
        }
        
        // Question marks
        long questionCount = lowerMessage.chars().filter(ch -> ch == '?').count();
        if (lowerMessage.contains("loan") || lowerMessage.contains("disburs")) {
            keywordScore += questionCount * 0.5;
        } else {
            keywordScore += questionCount * 0.2;
        }
        
        // Exclamation marks
        long exclamationCount = lowerMessage.chars().filter(ch -> ch == '!').count();
        keywordScore += exclamationCount * 0.5;
        
        // Time-sensitive words
        if (lowerMessage.contains("now") || lowerMessage.contains("today") || 
            lowerMessage.contains("fast") || lowerMessage.contains("quick")) {
            keywordScore += 1.0;
        }
        
        // 2. Regex-based scoring
        for (RegexRule rule : REGEX_RULES) {
            if (rule.pattern.matcher(lowerMessage).find()) {
                regexScore += rule.score;
                matchedRegex.add(rule.description + " (+" + rule.score + ")");
            }
        }
        
        // 3. Follow-up boost
        if (isFollowUp) {
            followUpScore = 2.0;
        }
        
        // Calculate final score
        double finalScore = keywordScore + regexScore + followUpScore;
        finalScore = Math.min(finalScore, 10.0); // Cap at 10
        
        // Generate reason
        String reason = generateReason(matchedKeywords, matchedRegex, isFollowUp, finalScore);
        
        return new UrgencyBreakdown(
            matchedKeywords, matchedRegex, isFollowUp,
            keywordScore, regexScore, followUpScore, finalScore, reason
        );
    }
    
    private String generateReason(List<String> keywords, List<String> regex, boolean followUp, double score) {
        List<String> reasons = new ArrayList<>();
        
        if (!keywords.isEmpty()) {
            reasons.add("Matched " + keywords.size() + " keyword(s)");
        }
        if (!regex.isEmpty()) {
            reasons.add("Matched " + regex.size() + " pattern(s)");
        }
        if (followUp) {
            reasons.add("Follow-up message (+2.0)");
        }
        
        if (reasons.isEmpty()) {
            return "No urgency indicators found";
        }
        
        return String.join(", ", reasons) + " → Score: " + String.format("%.1f", score);
    }
    
    public double calculateUrgencyScore(String messageBody) {
        UrgencyBreakdown breakdown = calculateUrgencyWithBreakdown(messageBody, false);
        return breakdown.getFinalScore();
    }
    
    public boolean isUrgent(String messageBody) {
        double score = calculateUrgencyScore(messageBody);
        return score >= 2.5;
    }
    
    public String getBreakdownAsJson(UrgencyBreakdown breakdown) {
        try {
            return objectMapper.writeValueAsString(breakdown);
        } catch (Exception e) {
            return "{}";
        }
    }
}
