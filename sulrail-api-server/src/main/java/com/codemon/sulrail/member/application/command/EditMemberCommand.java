package com.codemon.sulrail.member.application.command;

import org.springframework.web.multipart.MultipartFile;

public record EditMemberCommand(
        String nickname,
        String introduction,
        String mbti,
        MultipartFile profile
) { }
