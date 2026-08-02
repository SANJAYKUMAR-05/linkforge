package com.linkforge.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ShortUrlNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(
            ShortUrlNotFoundException ex) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
    }

    @ExceptionHandler(ShortUrlExpiredException.class)
    public ResponseEntity<ApiError> handleExpired(
            ShortUrlExpiredException ex) {

        return buildResponse(
                HttpStatus.GONE,
                ex.getMessage()
        );
    }

    @ExceptionHandler(ShortUrlDisabledException.class)
    public ResponseEntity<ApiError> handleDisabled(
            ShortUrlDisabledException ex) {

        return buildResponse(
                HttpStatus.FORBIDDEN,
                ex.getMessage()
        );
    }

    private ResponseEntity<ApiError> buildResponse(
            HttpStatus status,
            String message) {

        ApiError error = new ApiError(
                status.value(),
                status.getReasonPhrase(),
                message,
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(status)
                .body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
public ResponseEntity<ApiError> handleValidation(
        MethodArgumentNotValidException ex) {

    String message = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .findFirst()
            .map(error -> error.getDefaultMessage())
            .orElse("Invalid request");

    return buildResponse(
            HttpStatus.BAD_REQUEST,
            message
    );
}

@ExceptionHandler(RateLimitExceededException.class)
public ResponseEntity<ApiError> handleRateLimitExceeded(
        RateLimitExceededException ex) {

    return buildResponse(
            HttpStatus.TOO_MANY_REQUESTS,
            ex.getMessage()
    );
}


}