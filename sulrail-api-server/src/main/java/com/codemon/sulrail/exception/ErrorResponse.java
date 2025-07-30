package com.codemon.sulrail.exception;

public record ErrorResponse(
        Boolean success,
        String code,
        String message
) {
}
