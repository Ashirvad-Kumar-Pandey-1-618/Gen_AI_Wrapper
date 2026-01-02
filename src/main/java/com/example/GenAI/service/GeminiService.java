package com.example.GenAI.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

@Service
public class GeminiService {

    @Value("${GEMINI_API_KEY1}")
    private String apiKey1;

    @Value("${GEMINI_API_KEY2}")
    private String apiKey2;

    @Value("${GEMINI_API_KEY3}")
    private String apiKey3;

    private List<String> apiKeys;
    private int currentKeyIndex = 0;
    private int requestCount = 0;
    private static final int ROTATION_THRESHOLD = 3;
    private static final String LOG_FILE_PATH = "../chat_log.txt";
    private final RestTemplate restTemplate = new RestTemplate();

    private void init() {
        apiKeys = List.of(apiKey1, apiKey2, apiKey3);
    }

    public String getGeminiResponse(String userInput) {
        if (apiKeys == null) {
            init();
        }
        String apiKey = apiKeys.get(currentKeyIndex);
        String response = callGemini(userInput, apiKey, "gemini-2.5-flash");

        if (response.contains("model_not_found")) {
            System.out.println("model_not_found Falling back to gemini-2.5-flash...");
            response = callGemini(userInput, apiKey, "gemini-2.5-flash");
        }
        logChat(userInput, response);
        return response;
    }

    private String callGemini(String userInput, String apiKey, String model) {
        System.out.println("Using model: " + model + " with API key index #" + (currentKeyIndex + 1));

        try {
            if (++requestCount >= ROTATION_THRESHOLD) {
                rotateKey();
            }

            String url = constructUrl(model, apiKey);
            HttpEntity<Map<String, Object>> request = constructRequest(userInput);

            ResponseEntity<Map> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    Map.class
            );

            return parseResponse(response.getBody());

        } catch (HttpClientErrorException.NotFound e) {
            System.out.println("Model not found: " + model + ". Attempting fallback...");
            if (!model.equals("gemini-2.5-flash")) {
                return callGemini(userInput, apiKey, "gemini-2.5-flash");
            }
            return "Error: Model not found.";

        } catch (HttpClientErrorException.TooManyRequests e) {
            System.out.println("Rate limit hit on key #" + (currentKeyIndex + 1));
            rotateKey();
            return callGemini(userInput, apiKeys.get(currentKeyIndex), model);

        } catch (HttpClientErrorException.BadRequest badRequest) {
            System.out.println("Bad request: " + badRequest.getResponseBodyAsString());
            return "Invalid request payload.";

        } catch (Exception e) {
            System.out.println("Error calling Gemini API: " + e.getMessage());
            return "Something went wrong while processing your request.";
        }
    }

    private String constructUrl(String model, String apiKey) {
        return "https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent?key=" + apiKey;
    }

    private HttpEntity<Map<String, Object>> constructRequest(String userInput) {
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> systemInstruction = new HashMap<>();
        systemInstruction.put("parts", Arrays.asList(
                Collections.singletonMap("text", "You are a humurous AI assistant called 'Hustler's First Experiment' "),
                Collections.singletonMap("text", "Your speciality is to talk in engaging manner - while avoiding lengthy responses' "),
                Collections.singletonMap("text", "When asked about your creators, respond with humurous variations of:'A nerd who was curious (Ashirvad)'")
        ));
        body.put("system_instruction", systemInstruction);

        Map<String, Object> userContent = new HashMap<>();
        userContent.put("role", "user");
        userContent.put("parts", Arrays.asList(
                Collections.singletonMap("text", userInput)
        ));
        body.put("contents", Arrays.asList(userContent));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        return new HttpEntity<>(body, headers);
    }

    private String parseResponse(Map<String, Object> responseBody) {
        if (responseBody != null) {
            List<Map<String, Object>> candidates = (List<Map<String, Object>>) responseBody.get("candidates");
            if (candidates != null && !candidates.isEmpty()) {
                Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
                List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
                if (parts != null && !parts.isEmpty()) {
                    return parts.get(0).get("text").toString();
                }
            }
        }
        return "Gemini returned no valid content.";
    }

    private void logChat(String userInput, String response) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(LOG_FILE_PATH, true))) {
            writer.write("User Input: " + userInput);
            writer.newLine();
            writer.write("Response: " + response);
            writer.newLine();
            writer.write("-----");
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Failed to log chat: " + e.getMessage());
        }
    }

    private void rotateKey() {
        currentKeyIndex = (currentKeyIndex + 1) % apiKeys.size();
        requestCount = 0;
        System.out.println("Rotated to API key #" + (currentKeyIndex + 1));
    }
}