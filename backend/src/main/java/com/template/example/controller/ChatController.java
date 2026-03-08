package com.template.example.controller;

import com.template.example.model.dto.MessageDto;
import com.template.example.model.dto.RoomDto;
import com.template.example.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.base-url}/chat")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Allow frontend to call the APIs
public class ChatController {

    private final ChatService chatService;

    // --- REST APIs (for fetching history) ---

    @GetMapping("/users/{userId}/rooms")
    public ResponseEntity<List<RoomDto>> getUserRooms(@PathVariable Long userId) {
        return ResponseEntity.ok(chatService.getUserRooms(userId));
    }

    @GetMapping("/rooms/{roomId}/messages")
    public ResponseEntity<List<MessageDto>> getRoomMessages(@PathVariable Long roomId) {
        return ResponseEntity.ok(chatService.getRoomMessages(roomId));
    }

    // --- WebSocket Endpoints (for real-time messaging) ---

    @MessageMapping("/chat.sendMessage/{roomId}")
    @SendTo("/topic/room/{roomId}")
    public MessageDto sendMessage(@DestinationVariable Long roomId, @Payload MessageDto messageDto) {
        messageDto.setRoomId(roomId);
        return chatService.saveMessage(messageDto);
    }
}
