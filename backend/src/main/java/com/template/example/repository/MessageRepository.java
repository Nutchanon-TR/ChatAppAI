package com.template.example.repository;

import com.template.example.model.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query(value = "SELECT m.* FROM messages m WHERE m.room_id = :roomId ORDER BY m.created_at ASC", nativeQuery = true)
    List<Message> findMessagesByRoomId(@Param("roomId") Long roomId);
}
