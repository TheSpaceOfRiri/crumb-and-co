package com.crumbandco.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ChatRequest(
        @NotBlank(message = "Please type a message first.")
        @Size(max = 1000, message = "Your message is too long.")
        String message,

        @Size(max = 20, message = "Conversation history is too long.")
        List<@Valid ChatTurn> history
) {
    public record ChatTurn(
            @Pattern(regexp = "user|assistant", message = "Invalid message role.")
            String role,

            @NotBlank(message = "Empty history message.")
            @Size(max = 2000, message = "History message is too long.")
            String content
    ) {
    }
}
