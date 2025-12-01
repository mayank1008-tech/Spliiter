package com.example.spliiter.Exceptions;

public class APIexception extends RuntimeException{

    public APIexception() {};
    public APIexception(String message) {
        super(message);
    }
}
