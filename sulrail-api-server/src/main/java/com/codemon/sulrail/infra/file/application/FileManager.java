package com.codemon.sulrail.infra.file.application;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.FileErrorCode;
import com.codemon.sulrail.infra.file.application.command.UploadFileCommand;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class FileManager implements FileStore {
    private final Path profileDirectory;
    private final Path reviewDirectory;
    private final String remoteProfileDir;
    private final String remoteReviewDir;

    public FileManager(@Value("${file.path.profile}") String profileImagePath,
                       @Value("${file.path.review}") String reviewImagePath,
                       @Value("${file.full_path.profile}") String remoteProfileDir,
                       @Value("${file.full_path.review}") String remoteReviewDir
                       ) {
        this.profileDirectory = Paths.get(profileImagePath);
        this.reviewDirectory = Paths.get(reviewImagePath);
        this.remoteProfileDir = remoteProfileDir;
        this.remoteReviewDir = remoteReviewDir;
    }

    public List<String> store(UploadFileCommand command) {
        List<String> savedFileNames = new ArrayList<>();

        for (UploadFileCommand.File file : command.files()) {
            Path baseDirectory = switch (file.type()) {
                case PROFILE -> profileDirectory;
                case REVIEW -> reviewDirectory;
            };
            Path targetDirectory = baseDirectory.resolve(file.path()).normalize();

            try {
                Files.createDirectories(targetDirectory);
            } catch (IOException e) {
                throw new SulrailException(FileErrorCode.STORE_FAILURE);
            }

            String fileName = UUID.randomUUID() + getExtension(file.file());
            Path filePath = targetDirectory.resolve(fileName);

            try {
                log.info("파일 저장: {}", filePath);

                file.file().transferTo(filePath.toFile());

                String dir = switch (file.type()) {
                    case PROFILE -> remoteProfileDir;
                    case REVIEW -> remoteReviewDir + file.path();
                };

                savedFileNames.add(dir + fileName);
            } catch (IOException e) {
                throw new SulrailException(FileErrorCode.STORE_FAILURE);
            }
        }

        return savedFileNames;
    }

    private String getExtension(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();

        if (!originalFilename.contains(".")) {
            throw new SulrailException(FileErrorCode.STORE_FAILURE);
        }

        return originalFilename.substring(originalFilename.lastIndexOf("."));
    }

}
