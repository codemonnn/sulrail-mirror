package com.codemon.sulrail.feature.member.application.command;

import org.springframework.web.multipart.MultipartFile;

public record EditProfileImageCommand(
        MultipartFile profileImage
) {
}
