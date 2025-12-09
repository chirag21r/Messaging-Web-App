package com.branch.messaging.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStats {
    private Long totalMessages;
    private Long unreadMessages;
    private Long urgentMessages;
    private Long unreadUrgentMessages;
}

