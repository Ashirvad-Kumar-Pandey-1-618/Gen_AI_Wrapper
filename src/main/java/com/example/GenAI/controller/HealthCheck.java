package com.example.GenAI.controller;

import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;

@RestController
@RequestMapping("/api")
public class HealthCheck {

    private static final String LOG_FILE_PATH = "../chat_log.txt";
    @GetMapping("/health")
    public String health() {
        return "OK";
    }

    @GetMapping("/getChat")
    public ResponseEntity<FileSystemResource> downloadChatLog() {
        File logFile = new File(LOG_FILE_PATH);

        if (!logFile.exists()) {
            return ResponseEntity.notFound().build();
        }

        FileSystemResource resource = new FileSystemResource(logFile);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=chat_log.txt")
                .contentType(MediaType.TEXT_PLAIN)
                .body(resource);
    }


}
