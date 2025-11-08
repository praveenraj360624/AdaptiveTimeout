package com.example.adaptivetimeout.exception;

public class ServerTookLongToProcessException extends RuntimeException {
    public ServerTookLongToProcessException(String message) {
        super(message);
    }
}