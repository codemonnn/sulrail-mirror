package com.codemon.sulrail.infra.file.application.command;

import com.codemon.sulrail.infra.file.domain.FileType;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public record UploadFileCommand(
        List<File> files
) {
    public record File(
            MultipartFile file,
            String path,
            FileType type
    ) {
    }
}
