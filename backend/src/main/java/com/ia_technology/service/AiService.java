package com.ia_technology.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.ia_technology.model.Publication;

import java.util.*;

@Service
public class AiService {

    @Value("${groq.api.key}")
    private String apiKey;

    @Value("${groq.api.url}")
    private String apiUrl;

    @Value("${groq.model}")
    private String model;

    private final RestTemplate restTemplate = new RestTemplate();

    public String summarize(String abstract_) {
        String prompt = "Summarize this research abstract in 2-3 clear sentences for a non-specialist. Be concise:\n\n" + abstract_;
        return callGroq(prompt);
    }

    public String semanticSearch(String query, List<String> titles) {
        String titlesText = String.join("\n", titles);
        String prompt = "Given this search query: \"" + query + "\"\n\n" +
                "From these publication titles, return ONLY the numbers of the most relevant ones (max 5), separated by commas:\n\n" +
                titlesText + "\n\nReply with only numbers like: 1,3,5";
        return callGroq(prompt);
    }

    private String callGroq(String prompt) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);

        Map<String, Object> body = new HashMap<>();
        body.put("model", model);
        body.put("messages", List.of(message));
        body.put("max_tokens", 500);
        body.put("temperature", 0.3);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(apiUrl, request, Map.class);
            Map<String, Object> responseBody = response.getBody();
            List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
            Map<String, Object> choice = choices.get(0);
            Map<String, Object> msg = (Map<String, Object>) choice.get("message");
            return (String) msg.get("content");
        } catch (Exception e) {
            return "AI service unavailable: " + e.getMessage();
        }
    }
    public String chat(String question, List<Publication> relevantPublications) {
    StringBuilder context = new StringBuilder();
    context.append("You are a helpful research assistant for the IA Research platform. ");
    context.append("Answer questions based on the following publications. ");
    context.append("Always respond in the same language as the question. ");
    context.append("Be precise and cite publication titles when relevant. ");
    context.append("Prioritize information from the full content over the abstract.\n\n");
    context.append("=== AVAILABLE PUBLICATIONS ===\n\n");

    for (Publication pub : relevantPublications) {
        context.append("Title: ").append(pub.getTitle()).append("\n");
        if (pub.getDomain() != null)
            context.append("Domain: ").append(pub.getDomain().getName()).append("\n");
        if (pub.getPublicationDate() != null)
            context.append("Date: ").append(pub.getPublicationDate()).append("\n");

        // Use full content if available, otherwise fall back to abstract
        if (pub.getContent() != null && !pub.getContent().isEmpty()) {
            context.append("Full Content:\n").append(pub.getContent()).append("\n");
        } else if (pub.getAbstract_() != null) {
            context.append("Abstract: ").append(pub.getAbstract_()).append("\n");
        }
        context.append("---\n\n");
    }

    context.append("=== USER QUESTION ===\n").append(question);
    context.append("\n\nAnswer based on the publications above. Be helpful and detailed.");

    return callGroq(context.toString());
}
}