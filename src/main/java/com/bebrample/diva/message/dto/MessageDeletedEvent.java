package com.bebrample.diva.message.dto;

public record MessageDeletedEvent(Long messageId, Long channelId) {
}
