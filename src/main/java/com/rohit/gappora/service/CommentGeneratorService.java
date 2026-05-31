package com.rohit.gappora.service;

import com.rohit.gappora.domain.dto.CommentRequest;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Service
public class CommentGeneratorService {

    private final WebClient webClient;
    
    @Value("${gemini.api.url}")
    private String geminiApiUrl;

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    public CommentGeneratorService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    public String GenerateComment(CommentRequest commentRequest) {
        String prompt = buildPrompt(commentRequest);

        Map<String, Object> requestBody = Map.of(
                "contents",new Object[]{
                        Map.of("parts",new Object[]{
                                Map.of("text",prompt)
                        })
                }
        );

        String response = webClient.post()
                .uri(geminiApiUrl)
                .header("Content-Type","Application/json")
                .header("x-goog-api-key",geminiApiKey)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        return extractResponseContent(response);

    }

    private String extractResponseContent(String response) {
        try {
            ObjectMapper objectMapper = new ObjectMapper(); 
            JsonNode rootNode = objectMapper.readTree(response);
            return rootNode.path("candidates").get(0).path("content").path("parts").get(0).path("text").asString();
        } catch (Exception e) {
            return "Error processing request: " + e.getMessage();
        }
    }

    private String buildPrompt(CommentRequest commentRequest) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("""
                You are generating a LinkedIn comment.
                
                Goal:
                Create a comment that sounds like a real person reacting to the post.
                
                Requirements:
                
                - Sound natural and conversational.
                - React to something specific from the post.
                - Write like someone scrolling LinkedIn and leaving a genuine comment.
                - Avoid generic praise.
                - Avoid corporate language.
                - Avoid motivational speaker language.
                - Avoid sounding overly polished.
                - Keep it concise.
                - Prefer 1-2 sentences.
                - Maximum 4 sentences.
                - Use emojis only when natural.
                - Never insult the author.
                - Never explain the comment.
                - Do not use em dashes.
                - * Return only the comment. *
                """);
        if (commentRequest.getTone() != null && !commentRequest.getTone().isEmpty()) {
            prompt.append("- Keep the Tone as: ").append(commentRequest.getTone());
        }

        if (commentRequest.getUserDraft() != null && !commentRequest.getUserDraft().isEmpty()) {
            prompt.append("""
                    - The user has already started writing a comment.
                    
                    Your job is to improve, complete, or rewrite the user's draft while preserving its intent and style.
                    
                    Do not ignore the user's draft.
                    Do not completely replace it unless necessary: \n""").append(commentRequest.getUserDraft());
        }
        prompt.append("\n - Original Linkedin Post: \n ").append(commentRequest.getPostContent());
        return prompt.toString();
    }
}
