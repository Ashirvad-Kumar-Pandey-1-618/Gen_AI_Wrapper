package com.example.GenAI.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;

@Controller
public class ResumeController {
    private final Logger log = LoggerFactory.getLogger(ResumeController.class);
    private final AtomicInteger downloadCount = new AtomicInteger(0);

    @GetMapping("/download/resume")
    public ResponseEntity<Resource> downloadResume() throws IOException {
        Resource resource = new ClassPathResource("static/files/Resume_Ashirvad_Kumar_Pandey.pdf");
        if (!resource.exists()) {
            log.warn("Resume file not found");
            return ResponseEntity.notFound().build();
        }

        // increment and log
        int count = downloadCount.incrementAndGet();
        log.info("Resume downloaded. totalDownloads={}", count);

        String filename = "Resume_Ashirvad_Kumar_Pandey.pdf";
        String encoded = URLEncoder.encode(filename, StandardCharsets.UTF_8.toString()).replaceAll("\\+", "%20");

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encoded)
                .body(resource);
    }

    // Optional: expose an endpoint to read the count for admin/debug
    @GetMapping("/download/resume/count")
    public ResponseEntity<Integer> resumeCount() {
        return ResponseEntity.ok(downloadCount.get());
    }
}