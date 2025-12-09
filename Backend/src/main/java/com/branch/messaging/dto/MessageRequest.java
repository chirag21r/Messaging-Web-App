package com.branch.messaging.dto;

import lombok.Data;

@Data
public class MessageRequest {
    private Long userId;
    private String messageBody;
}

