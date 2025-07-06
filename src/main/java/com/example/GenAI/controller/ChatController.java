package com.example.GenAI.controller;

    import com.example.GenAI.service.GeminiService;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.stereotype.Controller;
    import org.springframework.web.bind.annotation.*;

    import java.util.HashMap;
    import java.util.Map;

    @Controller
    @RequestMapping("/chat")
    public class ChatController {

        @Autowired
        private GeminiService geminiService;

        // Serve the chat page
        @GetMapping
        public String chatPage() {
            return "chat"; // Ensure this matches the template file name
        }
    }

