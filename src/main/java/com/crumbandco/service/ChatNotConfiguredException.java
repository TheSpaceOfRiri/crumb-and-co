package com.crumbandco.service;

/** Thrown when no LLM API key is configured for CrumbBot. */
public class ChatNotConfiguredException extends RuntimeException {
    public ChatNotConfiguredException(String message) {
        super(message);
    }
}
