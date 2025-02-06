package com.olivia.demotest2.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ChatMessageDTO {
    private Long id;            // 消息ID
    private String content;     // 消息内容
    private LocalDateTime timestamp; // 消息时间
    private Long senderId;      // 发送者ID
    private Long receiverId;    // 接收者ID

    // Getters and Setters
}
