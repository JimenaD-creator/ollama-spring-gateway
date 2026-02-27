package com.lab.ai_gateway.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatRequest (
    @NotBlank(message = "Prompt not must be blank")
    @Size(max = 4000, message = "Prompt muest not exceed 4000 characters")
    String prompt,

    // Override the model for this request
    String model
    
){}
