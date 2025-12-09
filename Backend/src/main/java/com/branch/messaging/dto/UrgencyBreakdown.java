package com.branch.messaging.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UrgencyBreakdown {
    private List<String> matchedKeywords;
    private List<String> matchedRegex;
    private boolean followUpBoost;
    private double keywordScore;
    private double regexScore;
    private double followUpScore;
    private double finalScore;
    private String reason;
}

