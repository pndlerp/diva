package com.bebrample.diva.message.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MessageRequest(
                             @NotBlank String text) {
}
