package com.judge.controller;

import com.judge.service.LeaderboardService;
import com.judge.model.Leaderboard;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * LeaderboardHandler handles leaderboard-related endpoints:
 * GET /api/leaderboard - Get full leaderboard
 * GET /api/leaderboard/top/{limit} - Get top N entries
 * GET /api/leaderboard/user/{userId} - Get specific user's entry
 * GET /api/leaderboard/stats - Get leaderboard statistics
 */
public class LeaderboardHandler implements HttpHandler {

    private LeaderboardService leaderboardService;

    public LeaderboardHandler() {
        this.leaderboardService = new LeaderboardService();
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
            if (path.equals("/api/leaderboard")) {
                handleGetFullLeaderboard(exchange);
            } else if (path.startsWith("/api/leaderboard/top/")) {
                handleGetTopLeaderboard(exchange);
            } else if (path.startsWith("/api/leaderboard/user/")) {
                handleGetUserEntry(exchange);
            } else if (path.equals("/api/leaderboard/stats")) {
                handleGetStatistics(exchange);
            } else {
                sendResponse(exchange, 404, "{\"success\":false,\"message\":\"Endpoint not found\"}");
            }
        } else {
            sendResponse(exchange, 405, "{\"success\":false,\"message\":\"Method not allowed\"}");
        }
    }

    /**
     * Handles GET /api/leaderboard - Returns full leaderboard
     */
    private void handleGetFullLeaderboard(HttpExchange exchange) throws IOException {
        try {
            List<Leaderboard> leaderboard = leaderboardService.getFullLeaderboard();
            String jsonResponse = leaderboardService.leaderboardToJson(leaderboard);
            sendResponse(exchange, 200, jsonResponse);
        } catch (Exception e) {
            System.err.println("Error fetching full leaderboard: " + e.getMessage());
            sendResponse(exchange, 500, "{\"success\":false,\"message\":\"Failed to fetch leaderboard\"}");
        }
    }

    /**
     * Handles GET /api/leaderboard/top/{limit} - Returns top N entries
     */
    private void handleGetTopLeaderboard(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            String[] parts = path.split("/");
            
            if (parts.length < 5) {
                sendResponse(exchange, 400, "{\"success\":false,\"message\":\"Invalid limit parameter\"}");
                return;
            }

            try {
                int limit = Integer.parseInt(parts[4]);
                
                // Validate limit
                if (limit <= 0 || limit > 1000) {
                    sendResponse(exchange, 400, "{\"success\":false,\"message\":\"Limit must be between 1 and 1000\"}");
                    return;
                }

                List<Leaderboard> leaderboard = leaderboardService.getTopLeaderboard(limit);
                String jsonResponse = leaderboardService.leaderboardToJson(leaderboard);
                sendResponse(exchange, 200, jsonResponse);
                
            } catch (NumberFormatException e) {
                sendResponse(exchange, 400, "{\"success\":false,\"message\":\"Invalid limit format\"}");
            }
        } catch (Exception e) {
            System.err.println("Error fetching top leaderboard: " + e.getMessage());
            sendResponse(exchange, 500, "{\"success\":false,\"message\":\"Failed to fetch top leaderboard\"}");
        }
    }

    /**
     * Handles GET /api/leaderboard/user/{userId} - Returns specific user's entry
     */
    private void handleGetUserEntry(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            String[] parts = path.split("/");
            
            if (parts.length < 5) {
                sendResponse(exchange, 400, "{\"success\":false,\"message\":\"Invalid user ID\"}");
                return;
            }

            try {
                int userId = Integer.parseInt(parts[4]);
                String jsonResponse = leaderboardService.userLeaderboardToJson(userId);
                
                if (jsonResponse.contains("\"success\":false")) {
                    sendResponse(exchange, 404, jsonResponse);
                } else {
                    sendResponse(exchange, 200, jsonResponse);
                }
                
            } catch (NumberFormatException e) {
                sendResponse(exchange, 400, "{\"success\":false,\"message\":\"Invalid user ID format\"}");
            }
        } catch (Exception e) {
            System.err.println("Error fetching user leaderboard entry: " + e.getMessage());
            sendResponse(exchange, 500, "{\"success\":false,\"message\":\"Failed to fetch user entry\"}");
        }
    }

    /**
     * Handles GET /api/leaderboard/stats - Returns leaderboard statistics
     */
    private void handleGetStatistics(HttpExchange exchange) throws IOException {
        try {
            String jsonResponse = leaderboardService.getStatisticsJson();
            sendResponse(exchange, 200, jsonResponse);
        } catch (Exception e) {
            System.err.println("Error fetching leaderboard statistics: " + e.getMessage());
            sendResponse(exchange, 500, "{\"success\":false,\"message\":\"Failed to fetch statistics\"}");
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
