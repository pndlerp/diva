package com.bebrample.diva.message.dto;

import com.bebrample.diva.message.Message;

import java.time.LocalDateTime;

public record MessageResponse(Long messageId,
                              Long senderId,
                              Long channelId,
                              String text,
                              LocalDateTime date) {

    public static MessageResponse from(Message message){
        return new MessageResponse(
                message.getId(),
                message.getSender().getId(),
                message.getChannel().getId(),
                message.getText(),
                message.getLocalDateTime());
    }
}
