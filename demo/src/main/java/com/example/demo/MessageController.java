package com.example.demo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing a simple endpoint to demonstrate Spring Cloud Config
 * property consumption in a client service.
 *
 * <p>The {@code demo.message} property is expected to come from:
 * <ul>
 *   <li>Remote Config Server (preferred when available)</li>
 *   <li>Local application properties</li>
 *   <li>Fallback literal {@code default-message}</li>
 * </ul>
 */
@RestController
public class MessageController {

    /**
     * Message resolved from externalized configuration.
     */
    @Value("${demo.message:default-message}")
    private String message;

    /**
     * Returns the configured message.
     *
     * @return current value of {@code demo.message}
     */
    @GetMapping("/message")
    public String message() {
        return message;
    }
}
