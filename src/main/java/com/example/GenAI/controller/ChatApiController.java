package com.example.GenAI.controller;

import com.example.GenAI.service.GeminiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
    @RequestMapping("/chat/api")
    public class ChatApiController {
    
        @Autowired
        private GeminiService geminiService;
    
        @PostMapping
        public Map<String, String> processMessage(@RequestBody Map<String, String> request) {
            String userMessage = request.get("userMessage");
            String geminiReply;
            try {
                geminiReply = geminiService.getGeminiResponse(userMessage);
            } catch (Exception e) {
                geminiReply = "Error while processing your message.";
                e.printStackTrace();
            }
            //printind User message & response:
            System.out.println("User Message: " + userMessage);
            System.out.println("Gemini Reply: " + geminiReply);
            Map<String, String> response = new HashMap<>();
            response.put("geminiReply", geminiReply);
            return response;
        }
    }
