package com.example.ticket_reservation.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
public class ErrorResponseWriter {

    public void writeError(HttpServletResponse response, int status, String error, String message) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        
        // Escape quotes in message to prevent invalid JSON
        String cleanMessage = (message != null) ? message.replace("\"", "\\\"").replace("\n", " ") : "";

        String jsonResponse = String.format(
            "{\"status\":%d,\"error\":\"%s\",\"message\":\"%s\",\"timestamp\":\"%s\"}",
            status, error, cleanMessage, LocalDateTime.now()
        );

        response.getWriter().write(jsonResponse);
    }
}