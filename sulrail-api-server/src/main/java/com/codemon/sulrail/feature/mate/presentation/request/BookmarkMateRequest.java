package com.codemon.sulrail.feature.mate.presentation.request;

import com.codemon.sulrail.feature.mate.application.command.BookmarkMateCommand;
import jakarta.validation.constraints.NotNull;

public record BookmarkMateRequest(
        @NotNull(message = "동행 구인 ID는 필수입니다")
        Long id
) {
    public BookmarkMateCommand toCommand() {
        return new BookmarkMateCommand(id);
    }
}
