package com.codemon.sulrail.feature.member.presentation.request;

import com.codemon.sulrail.feature.member.application.command.EditMemberCommand;
import jakarta.validation.constraints.NotBlank;

public record EditMemberRequest(
        @NotBlank(message = "닉네임은 필수 입력값입니다.")
        String nickname,
        String introduction,
        String mbti
) {
    public EditMemberCommand toCommand() {
        return new EditMemberCommand(nickname, introduction, mbti);
    }
}
