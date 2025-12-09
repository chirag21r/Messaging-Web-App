package com.branch.messaging.controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
public class WebSocketController {
    
    @MessageMapping("/hello")
    @SendTo("/topic/messages")
    public String greeting(String message) {
        return message;
    }
}

