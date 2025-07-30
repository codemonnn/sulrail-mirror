package com.codemon.sulrail.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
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

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException e) {
        log.error("RuntimeException 발생: {}", e);

        ErrorResponse response = new ErrorResponse(false, "IS50000", "알 수 없는 오류가 발생했습니다");

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
