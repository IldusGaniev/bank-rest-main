package com.example.bankcards.bank_restmain.exception;

import lombok.Data;

import java.util.Date;

@Data
public class AppError {
    private String status;
    private String message;
    private String devMessage;
    private Date timestamp;

    public AppError(String status, String message, String devMessage) {
        this.status = status;
        this.message = message;
        this.devMessage = devMessage;
        this.timestamp = new Date();
    }

    public AppError(String status, String message) {
        this.status = status;
        this.message = message;
        this.devMessage = message;
        this.timestamp = new Date();
    }
}
