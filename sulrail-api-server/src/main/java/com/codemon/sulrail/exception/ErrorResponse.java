package com.codemon.sulrail.exception;

public record ErrorResponse(
        String code,
        String message
) {
    static final Boolean success = false;
}
