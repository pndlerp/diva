package com.bebrample.diva.message.dto;

public record WebSocketEvent<T>(EventType event, T payload) {
}
