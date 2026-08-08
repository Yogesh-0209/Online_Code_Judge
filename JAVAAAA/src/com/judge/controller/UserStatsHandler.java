package com.judge.controller;

import com.judge.service.UserStatsService;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.nio.charset.StandardCharsets;

/**
 * UserStatsHandler handles user statistics endpoints:
 * GET /api/user/stats/{userId} - Get user statistics
 * GET /api/user/recent/{userId} - Get recent submissions
 */
public class UserStatsHandler implements HttpHandler {

    private UserStatsService userStatsService;

    public UserStatsHandler() {
        this.userStatsService = new UserStatsService();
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
            if (path.startsWith("/api/user/stats/")) {
                handleGetUserStats(exchange);
            } else if (path.startsWith("/api/user/recent/")) {
                handleGetRecentSubmissions(exchange);
            } else {
                sendResponse(exchange, 404, "{\"success\":false,\"message\":\"Endpoint not found\"}");
            }
        } else {
            sendResponse(exchange, 405, "{\"success\":false,\"message\":\"Method not allowed\"}");
        }
    }

    /**
     * Handles GET /api/user/stats/{userId} - Returns user statistics
     */
    private void handleGetUserStats(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            String[] parts = path.split("/");
            
            if (parts.length < 5) {
                sendResponse(exchange, 400, "{\"success\":false,\"message\":\"Invalid user ID\"}");
                return;
            }

            try {
                int userId = Integer.parseInt(parts[4]);
                String jsonResponse = userStatsService.getUserStatsJson(userId);
                
                if (jsonResponse.contains("\"success\":false")) {
                    sendResponse(exchange, 404, jsonResponse);
                } else {
                    sendResponse(exchange, 200, jsonResponse);
                }
                
            } catch (NumberFormatException e) {
                sendResponse(exchange, 400, "{\"success\":false,\"message\":\"Invalid user ID format\"}");
            }
        } catch (Exception e) {
            System.err.println("Error fetching user stats: " + e.getMessage());
            sendResponse(exchange, 500, "{\"success\":false,\"message\":\"Failed to fetch user statistics\"}");
        }
    }

    /**
     * Handles GET /api/user/recent/{userId} - Returns recent submissions
     */
    private void handleGetRecentSubmissions(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            String[] parts = path.split("/");
            
            if (parts.length < 5) {
                sendResponse(exchange, 400, "{\"success\":false,\"message\":\"Invalid user ID\"}");
                return;
            }

            try {
                int userId = Integer.parseInt(parts[4]);
                int limit = 10; // Default limit
                
                // Check if limit is specified in query string
                String query = exchange.getRequestURI().getQuery();
                if (query != null && query.contains("limit=")) {
                    String[] params = query.split("&");
                    for (String param : params) {
                        if (param.startsWith("limit=")) {
                            limit = Integer.parseInt(param.substring(6));
                        }
                    }
                }
                
                String jsonResponse = userStatsService.getRecentSubmissionsJson(userId, limit);
                sendResponse(exchange, 200, jsonResponse);
                
            } catch (NumberFormatException e) {
                sendResponse(exchange, 400, "{\"success\":false,\"message\":\"Invalid user ID format\"}");
            }
        } catch (Exception e) {
            System.err.println("Error fetching recent submissions: " + e.getMessage());
            sendResponse(exchange, 500, "{\"success\":false,\"message\":\"Failed to fetch recent submissions\"}");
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
}
