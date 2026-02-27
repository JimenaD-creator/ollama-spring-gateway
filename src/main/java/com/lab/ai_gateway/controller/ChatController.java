package com.lab.ai_gateway.controller;

import com.lab.ai_gateway.exception.ServiceUnavailableException;
import com.lab.ai_gateway.model.ChatRequest;
import com.lab.ai_gateway.model.ChatResponse;
import com.lab.ai_gateway.service.ChatService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpServerErrorException.ServiceUnavailable;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/chat")
public class ChatController {

    // TODO A: Declare ChatService field and add constructor injection

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/models")
    public ResponseEntity<java.util.List<String>> getModels() {
    
    java.util.List<String> models = java.util.List.of("llama3", "mistral", "phi3");
    return ResponseEntity.ok(models);
}

    @PostMapping
    public Mono<ResponseEntity<ChatResponse>> chat(@Valid @RequestBody ChatRequest request) {
        return chatService.chat(request)
                .map(ResponseEntity::ok)
                .onErrorResume(ServiceUnavailableException.class, ex -> 
                    Mono.just(ResponseEntity
                        .status(HttpStatus.SERVICE_UNAVAILABLE)
                        .build())
                );
    }


}

