package com.codemon.sulrail.member.presentation.request;

import com.codemon.sulrail.member.application.command.EditMemberCommand;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.multipart.MultipartFile;

public record EditMemberRequest(
        @NotBlank(message = "닉네임은 필수 입력값입니다.")
        String nickname,
        String introduction,
        String mbti,
        MultipartFile profile
) {
    public EditMemberCommand toCommand() {
        return new EditMemberCommand(nickname, introduction, mbti, profile);
    }
}
