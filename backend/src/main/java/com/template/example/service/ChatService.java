package com.template.example.service;

import com.template.example.model.dto.MessageDto;
import com.template.example.model.dto.RoomDto;
import com.template.example.model.entity.Message;
import com.template.example.model.entity.Room;
import com.template.example.model.entity.User;
import com.template.example.repository.MessageRepository;
import com.template.example.repository.RoomRepository;
import com.template.example.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final RoomRepository roomRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    public List<RoomDto> getUserRooms(Long userId) {
        return roomRepository.findRoomsByUserId(userId).stream()
                .map(this::mapToRoomDto)
                .collect(Collectors.toList());
    }

    public List<MessageDto> getRoomMessages(Long roomId) {
        return messageRepository.findMessagesByRoomId(roomId).stream()
                .map(this::mapToMessageDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public MessageDto saveMessage(MessageDto messageDto) {
        Room room = roomRepository.findById(messageDto.getRoomId())
                .orElseThrow(() -> new RuntimeException("Room not found"));
        User sender = userRepository.findById(messageDto.getSenderId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Message message = new Message();
        message.setRoom(room);
        message.setSender(sender);
        message.setContent(messageDto.getContent());

        Message savedMessage = messageRepository.save(message);

        MessageDto savedDto = mapToMessageDto(savedMessage);
        savedDto.setSenderName(sender.getUsername());
        return savedDto;
    }

    private RoomDto mapToRoomDto(Room room) {
        RoomDto dto = new RoomDto();
        dto.setId(room.getId());
        dto.setName(room.getName());
        dto.setIsGroup(room.getIsGroup());
        dto.setCreatedAt(room.getCreatedAt());
        return dto;
    }

    private MessageDto mapToMessageDto(Message message) {
        MessageDto dto = new MessageDto();
        dto.setId(message.getId());
        dto.setRoomId(message.getRoom().getId());
        dto.setSenderId(message.getSender().getId());
        dto.setSenderName(message.getSender().getUsername());
        dto.setContent(message.getContent());
        dto.setCreatedAt(message.getCreatedAt() == null ? LocalDateTime.now() : message.getCreatedAt());
        return dto;
    }
}
