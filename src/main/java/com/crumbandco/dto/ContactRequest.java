package com.crumbandco.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ContactRequest(
        @NotBlank(message = "Please enter your full name.")
        @Size(min = 2, max = 100, message = "Your name must be between 2 and 100 characters.")
        String fullName,

        @NotBlank(message = "Please enter your email address.")
        @Email(message = "Please enter a valid email address.")
        @Size(max = 150, message = "Your email address is too long.")
        String email,

        @Pattern(regexp = "^$|^[+0-9][0-9\\s-]{6,19}$",
                message = "Please enter a valid phone number, or leave it empty.")
        String phone,

        @NotBlank(message = "Please enter a subject.")
        @Size(min = 3, max = 150, message = "The subject must be between 3 and 150 characters.")
        String subject,

        @NotBlank(message = "Please write a message.")
        @Size(min = 10, max = 2000, message = "Your message must be between 10 and 2000 characters.")
        String message
) {
}
