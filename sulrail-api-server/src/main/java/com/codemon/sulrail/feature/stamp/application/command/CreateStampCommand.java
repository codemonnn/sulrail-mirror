package com.codemon.sulrail.feature.stamp.application.command;

public record CreateStampCommand(
        Double latitude,
        Double longitude
) {
}
