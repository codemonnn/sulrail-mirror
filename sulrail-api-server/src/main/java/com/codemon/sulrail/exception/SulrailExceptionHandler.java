package com.codemon.sulrail.exception;

import com.codemon.sulrail.exception.code.CommonErrorCode;
import com.codemon.sulrail.exception.code.ErrorCode;
import com.fasterxml.jackson.databind.exc.ValueInstantiationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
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

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        log.error("MethodArgumentNotValidException 발생: {}", e);

        StringBuilder messages = new StringBuilder();
        for (FieldError error : e.getBindingResult().getFieldErrors()) {
            messages.append(error.getDefaultMessage()).append(", ");
        }
        messages.deleteCharAt(messages.length() - 1);
        messages.deleteCharAt(messages.length() - 1);

        ErrorCode code = CommonErrorCode.BAD_REQUEST;
        ErrorResponse response = new ErrorResponse(false, code.getCode(), messages.toString());

        return ResponseEntity.status(code.getHttpStatus()).body(response);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingServletRequestParameterException(MissingServletRequestParameterException e) {
        log.error("MissingServletRequestParameterException 발생: {}", e);

        ErrorCode code = CommonErrorCode.BAD_REQUEST;
        ErrorResponse response = new ErrorResponse(false, code.getCode(), String.format("파라미터 %s가 누락되었습니다", e.getParameterName()));

        return ResponseEntity.status(code.getHttpStatus()).body(response);
    }


    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {
        if (e.getCause() instanceof ValueInstantiationException valueInstantiationException) {
            if (valueInstantiationException.getCause() instanceof SulrailException sulrailException) {
                return handleSulrailException(sulrailException);
            }
        }

        log.error("HttpMessageNotReadableException 발생: {}", e);

        ErrorCode code = CommonErrorCode.BAD_REQUEST;
        ErrorResponse response = new ErrorResponse(false, code.getCode(), "HTTP 메시지를 읽는 데 실패하였습니다 요청 양식을 다시 확인해주세요");

        return ResponseEntity.status(code.getHttpStatus()).body(response);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException e) {
        log.error("RuntimeException 발생: {}", e);

        ErrorCode code = CommonErrorCode.INTERNAL_SERVER_ERROR;
        ErrorResponse response = new ErrorResponse(false, code.getCode(), code.getMessage());

        return ResponseEntity.status(code.getHttpStatus()).body(response);
    }
}
