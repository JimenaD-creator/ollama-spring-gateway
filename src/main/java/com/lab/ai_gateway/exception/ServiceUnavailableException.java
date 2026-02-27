package com.lab.ai_gateway.exception;

public class ServiceUnavailableException extends RuntimeException {
    public ServiceUnavailableException(String message){
        super(message);
    }
    
}
