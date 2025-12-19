package com.example.bankcards.bank_restmain.exception.handler;

import com.example.bankcards.bank_restmain.exception.AppError;
import com.example.bankcards.bank_restmain.exception.BadRequestException;
import com.example.bankcards.bank_restmain.exception.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalHandlerException {

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<AppError> handleBadRequestException(BadRequestException e) {
        return buildExceptionResponse(
                HttpStatus.BAD_REQUEST,
                "Не корректный запрос",
                e
        );
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<AppError> handleNotFoundException(NotFoundException e) {
        return buildExceptionResponse(
                HttpStatus.NOT_FOUND,
                "Данные не найдены",
                e
        );
    }

    private ResponseEntity<AppError> buildExceptionResponse(HttpStatus status, String message, Throwable cause) {
        AppError errorResponse = new AppError(
                status.getReasonPhrase(),
                message,
                cause.getMessage()
        );
        return ResponseEntity.status(status).body(errorResponse);
    }
}
