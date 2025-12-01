package com.example.spliiter.Security.Response;

import lombok.Data;

@Data
public class MessageResponse {
    private String message;
    public MessageResponse(String message){
        this.message = message;
    }
}
