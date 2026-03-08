package com.template.example.model.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class RoomDto {
    private Long id;
    private String name;
    private Boolean isGroup;
    private LocalDateTime createdAt;
}
