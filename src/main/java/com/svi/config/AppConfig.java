package com.svi.config;

import javax.annotation.Resource;
import javax.enterprise.context.ApplicationScoped;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@ApplicationScoped
public class AppConfig {
    public static final String FILE_EXTENSION = ".txt";

    @Resource(name = "recordsPath")
    private String recordsPath;

    public Path getRecordsPath() {
        return Paths.get(recordsPath == null ? "records" : recordsPath);
    }

    public void ensureRecordsDirectory() throws IOException {
        Files.createDirectories(getRecordsPath());
    }
}
