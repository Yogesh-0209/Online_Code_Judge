package com.judge.controller;

import com.judge.service.QuestionService;
import com.judge.model.Question;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * QuestionHandler handles question-related endpoints:
 * GET /api/questions - Get all questions
 * GET /api/questions/{id} - Get specific question
 * GET /api/hint/{questionId} - Get video hint for question
 * GET /api/questions/difficulty/{level} - Get questions by difficulty
 */
public class QuestionHandler implements HttpHandler {

    private QuestionService questionService;

    public QuestionHandler() {
        this.questionService = new QuestionService();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // Add CORS headers
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Content-Type", "application/json");

        if ("OPTIONS".equals(exchange.getRequestMethod())) {
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type, Authorization");
            exchange.sendResponseHeaders(200, -1);
            return;
        }

        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        // Route based on path and method
        if (method.equals("GET")) {
            if (path.equals("/api/questions")) {
                handleGetAllQuestions(exchange);
            } else if (path.startsWith("/api/questions/") && path.split("/").length == 4) {
                // /api/questions/{id} - Get specific question
                handleGetQuestionById(exchange);
            } else if (path.startsWith("/api/hint/")) {
                // /api/hint/{questionId} - Get video hint
                handleGetVideoHint(exchange);
            } else if (path.startsWith("/api/questions/difficulty/")) {
                // /api/questions/difficulty/{level} - Get questions by difficulty
                handleGetQuestionsByDifficulty(exchange);
            } else {
                sendResponse(exchange, 404, "{\"success\":false,\"message\":\"Endpoint not found\"}");
            }
        } else {
            sendResponse(exchange, 405, "{\"success\":false,\"message\":\"Method not allowed\"}");
        }
    }

    /**
     * Handles GET /api/questions - Returns all questions
     */
    private void handleGetAllQuestions(HttpExchange exchange) throws IOException {
        try {
            List<Question> questions = questionService.getAllQuestions();
            String jsonResponse = questionService.questionsToJson(questions);
            sendResponse(exchange, 200, jsonResponse);
        } catch (Exception e) {
            System.err.println("Error fetching all questions: " + e.getMessage());
            sendResponse(exchange, 500, "{\"success\":false,\"message\":\"Failed to fetch questions\"}");
        }
    }

    /**
     * Handles GET /api/questions/{id} - Returns specific question
     */
    private void handleGetQuestionById(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            String[] parts = path.split("/");
            
            if (parts.length < 4) {
                sendResponse(exchange, 400, "{\"success\":false,\"message\":\"Invalid question ID\"}");
                return;
            }

            try {
                int questionId = Integer.parseInt(parts[3]);
                Question question = questionService.getQuestionById(questionId);
                
                if (question != null) {
                    String jsonResponse = questionService.questionToJson(question);
                    sendResponse(exchange, 200, jsonResponse);
                } else {
                    sendResponse(exchange, 404, "{\"success\":false,\"message\":\"Question not found\"}");
                }
            } catch (NumberFormatException e) {
                sendResponse(exchange, 400, "{\"success\":false,\"message\":\"Invalid question ID format\"}");
            }
        } catch (Exception e) {
            System.err.println("Error fetching question by ID: " + e.getMessage());
            sendResponse(exchange, 500, "{\"success\":false,\"message\":\"Failed to fetch question\"}");
        }
    }

    /**
     * Handles GET /api/hint/{questionId} - Returns video hint URL
     */
    private void handleGetVideoHint(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            String[] parts = path.split("/");
            
            if (parts.length < 3) {
                sendResponse(exchange, 400, "{\"success\":false,\"message\":\"Invalid question ID\"}");
                return;
            }

            try {
                int questionId = Integer.parseInt(parts[2]);
                String videoUrl = questionService.getVideoHint(questionId);
                
                if (videoUrl != null && !videoUrl.trim().isEmpty()) {
                    String jsonResponse = String.format(
                        "{\"success\":true,\"data\":{\"questionId\":%d,\"videoUrl\":\"%s\"}}",
                        questionId, escapeJson(videoUrl)
                    );
                    sendResponse(exchange, 200, jsonResponse);
                } else {
                    String jsonResponse = String.format(
                        "{\"success\":false,\"message\":\"No video hint available for question %d\"}",
                        questionId
                    );
                    sendResponse(exchange, 404, jsonResponse);
                }
            } catch (NumberFormatException e) {
                sendResponse(exchange, 400, "{\"success\":false,\"message\":\"Invalid question ID format\"}");
            }
        } catch (Exception e) {
            System.err.println("Error fetching video hint: " + e.getMessage());
            sendResponse(exchange, 500, "{\"success\":false,\"message\":\"Failed to fetch video hint\"}");
        }
    }

    /**
     * Handles GET /api/questions/difficulty/{level} - Returns questions by difficulty
     */
    private void handleGetQuestionsByDifficulty(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            String[] parts = path.split("/");
            
            if (parts.length < 5) {
                sendResponse(exchange, 400, "{\"success\":false,\"message\":\"Invalid difficulty level\"}");
                return;
            }

            String difficulty = parts[4];
            
            // Validate difficulty level
            if (!difficulty.equalsIgnoreCase("easy") && 
                !difficulty.equalsIgnoreCase("medium") && 
                !difficulty.equalsIgnoreCase("hard")) {
                sendResponse(exchange, 400, "{\"success\":false,\"message\":\"Invalid difficulty level. Use: easy, medium, or hard\"}");
                return;
            }

            List<Question> questions = questionService.getQuestionsByDifficulty(difficulty);
            String jsonResponse = questionService.questionsToJson(questions);
            sendResponse(exchange, 200, jsonResponse);
            
        } catch (Exception e) {
            System.err.println("Error fetching questions by difficulty: " + e.getMessage());
            sendResponse(exchange, 500, "{\"success\":false,\"message\":\"Failed to fetch questions by difficulty\"}");
        }
    }

    /**
     * Sends JSON response
     */
    private void sendResponse(HttpExchange exchange, int statusCode, String jsonBody) throws IOException {
        byte[] bytes = jsonBody.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    /**
     * Escapes special characters for JSON
     */
    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
}
