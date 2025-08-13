package com.codemon.sulrail.infra.file.application;

import com.codemon.sulrail.infra.file.application.command.UploadFileCommand;

import java.util.List;

public interface FileStore {
    List<String> store(UploadFileCommand command);
    void delete(String path);
}
