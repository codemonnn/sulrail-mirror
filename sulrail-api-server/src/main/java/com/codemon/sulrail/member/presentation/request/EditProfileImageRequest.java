package com.codemon.sulrail.member.presentation.request;

import com.codemon.sulrail.member.application.command.EditProfileImageCommand;
import org.springframework.web.multipart.MultipartFile;

public record EditProfileImageRequest(
        MultipartFile profileImage
) {
    public EditProfileImageCommand toCommand() {
        return new EditProfileImageCommand(profileImage);
    }
}
