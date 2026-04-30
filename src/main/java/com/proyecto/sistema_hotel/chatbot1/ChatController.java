package com.proyecto.sistema_hotel.chatbot1;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/chatbot")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/ask")
    public String ask(
            @RequestParam(value = "prompt") String prompt,
            @RequestParam(value = "sessionId", required = false, defaultValue = "default") String sessionId) {
        return chatService.askQuestion(sessionId, prompt);
    }

    @DeleteMapping("/session")
    public void limpiarSesion(
            @RequestParam(value = "sessionId", defaultValue = "default") String sessionId) {
        chatService.limpiarSesion(sessionId);
    }
}