package com.example.GenAI.controller;

import com.example.GenAI.service.TelegramService;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/telegram")
public class TelegramController {

    @Autowired
    private TelegramService telegramService;

    @PostMapping("/webhook")
    public void handleWebhook(@RequestBody String update) {
        try {
            JSONObject updateJson = new JSONObject(update);
            telegramService.processUpdate(updateJson);
        } catch (Exception e) {
            System.err.println("Error processing webhook update: " + e.getMessage());
        }
    }
}