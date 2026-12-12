package com.bebrample.diva.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MessageRequest(
                             @NotBlank String text,
                             @NotNull Long channelId) {
}
