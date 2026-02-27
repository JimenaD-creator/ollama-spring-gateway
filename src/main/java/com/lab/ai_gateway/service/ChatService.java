package com.lab.ai_gateway.service;

import com.lab.ai_gateway.client.OllamaClient;
import com.lab.ai_gateway.model.ChatRequest;
import com.lab.ai_gateway.model.ChatResponse;
import com.lab.ai_gateway.model.OllamaRequest;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.concurrent.atomic.AtomicInteger;

import javax.naming.ServiceUnavailableException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import reactor.core.publisher.Mono;

@Service
@EnableScheduling
public class ChatService {
    private final AtomicInteger requestCounter = new AtomicInteger(0);
    private final OllamaClient ollamaClient;


    @Scheduled(fixedRate = 60000)
    public void resetCounter() {
        requestCounter.set(0);
  
    }

    @Value("${ai.engine.model}") 
    private String defaultModel;

    // TODO 1: Constructor injection
    public ChatService(OllamaClient ollamaClient) {
        this.ollamaClient = ollamaClient;
    }

    public Mono<ChatResponse> chat(ChatRequest request) {
        if (requestCounter.incrementAndGet() > 10) {
            return Mono.error(new ResponseStatusException(
                HttpStatus.TOO_MANY_REQUESTS, "Rate limit exceeded: 10 requests per minute"));
        }
        long start = System.currentTimeMillis();

        // TODO 2: Logic to decide which model to use
        String model = (request.model() != null && !request.model().isBlank()) 
                       ? request.model() 
                       : defaultModel;

        // TODO 3: Build the internal OllamaRequest (disable streaming for now)
        OllamaRequest ollamaRequest = new OllamaRequest(model, request.prompt(), false);

        // TODO 4: Call the client and map the result
        return ollamaClient.generate(ollamaRequest)
                .map(responseText -> {
                    long durationMs = System.currentTimeMillis() - start;
                    return ChatResponse.of(responseText, model, durationMs);
                })
                .onErrorMap(ex -> new ServiceUnavailableException("AI engine available: " + ex.getMessage()
            ));
    }
}