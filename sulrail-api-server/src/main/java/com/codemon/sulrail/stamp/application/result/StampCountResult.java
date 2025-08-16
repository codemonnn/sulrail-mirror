package com.codemon.sulrail.stamp.application.result;

public record StampCountResult(
        boolean success,
        int totalStampCount,
        int myStampCount
) {
}
