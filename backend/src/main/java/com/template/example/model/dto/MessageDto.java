package com.template.example.model.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MessageDto {
    private Long id;
    private Long roomId;
    private Long senderId;
    private String senderName; // Formatted/fetched on layer above or via join
    private String content;
    private LocalDateTime createdAt;
}
