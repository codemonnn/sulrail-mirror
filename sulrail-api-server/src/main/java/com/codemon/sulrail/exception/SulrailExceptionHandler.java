package com.codemon.sulrail.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class SulrailExceptionHandler {
    @ExceptionHandler(SulrailException.class)
    public ResponseEntity<ErrorResponse> handleSulrailException(SulrailException e) {
        log.error("SulrailException[{}] 발생: {}", e.getCode(), e.getMessage());

        ErrorResponse response = new ErrorResponse(false, e.getCode(), e.getMessage());

        return ResponseEntity.status(e.getHttpStatus()).body(response);
    }
}
