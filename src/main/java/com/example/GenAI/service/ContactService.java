package com.example.GenAI.service;

import com.example.GenAI.dto.ContactForm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ContactService {
    private final Logger log = LoggerFactory.getLogger(ContactService.class);

    public void handleContact(ContactForm form) {
        // Minimal: log the submission
        log.info("Contact submission from {} <{}> subject='{}' message='{}'",
                form.getName(), form.getEmail(), form.getSubject(), form.getMessage());

        // Optional: persist to DB or send email using JavaMailSender
        // Example: sendEmail(form);
    }

    // Add email or DB methods here if needed
}