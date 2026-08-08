package com.judge.controller;

import com.judge.service.AuthService;
import com.judge.model.User;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * AuthHandler handles authentication endpoints:
 * POST /api/register - User registration
 * POST /api/login - User login
 * POST /api/logout - User logout
 */
public class AuthHandler implements HttpHandler {

    private AuthService authService;

    public AuthHandler() {
        this.authService = new AuthService();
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
        if (path.equals("/api/register") && method.equals("POST")) {
            handleRegister(exchange);
        } else if (path.equals("/api/login") && method.equals("POST")) {
            handleLogin(exchange);
        } else if (path.equals("/api/logout") && method.equals("POST")) {
            handleLogout(exchange);
        } else {
            sendResponse(exchange, 404, "{\"success\":false,\"message\":\"Endpoint not found\"}");
        }
    }

    /**
     * Handles user registration
     * Expected JSON body: {"username":"...", "email":"...", "password":"..."}
     */
    private void handleRegister(HttpExchange exchange) throws IOException {
        try {
            String body = readRequestBody(exchange);
            Map<String, String> data = parseJsonBody(body);

            String username = data.get("username");
            String email = data.get("email");
            String password = data.get("password");

            AuthService.AuthResult result = authService.register(username, email, password);

            if (result.isSuccess()) {
                User user = result.getUser();
                String response = String.format(
                    "{\"success\":true,\"message\":\"%s\",\"data\":{" +
                    "\"id\":%d,\"username\":\"%s\",\"email\":\"%s\"," +
                    "\"sessionToken\":\"%s\"}}",
                    result.getMessage(),
                    user.getId(),
                    escapeJson(user.getUsername()),
                    escapeJson(user.getEmail()),
                    result.getSessionToken()
                );
                sendResponse(exchange, 201, response);
            } else {
                sendResponse(exchange, 400, String.format(
                    "{\"success\":false,\"message\":\"%s\"}", result.getMessage()
                ));
            }

        } catch (Exception e) {
            System.err.println("Registration error: " + e.getMessage());
            sendResponse(exchange, 500, "{\"success\":false,\"message\":\"Registration failed\"}");
        }
    }

    /**
     * Handles user login
     * Expected JSON body: {"username":"...", "password":"..."}
     */
    private void handleLogin(HttpExchange exchange) throws IOException {
        try {
            String body = readRequestBody(exchange);
            Map<String, String> data = parseJsonBody(body);

            String username = data.get("username");
            String password = data.get("password");

            AuthService.AuthResult result = authService.login(username, password);

            if (result.isSuccess()) {
                User user = result.getUser();
                String response = String.format(
                    "{\"success\":true,\"message\":\"%s\",\"data\":{" +
                    "\"id\":%d,\"username\":\"%s\",\"email\":\"%s\"," +
                    "\"sessionToken\":\"%s\"}}",
                    result.getMessage(),
                    user.getId(),
                    escapeJson(user.getUsername()),
                    escapeJson(user.getEmail()),
                    result.getSessionToken()
                );
                sendResponse(exchange, 200, response);
            } else {
                sendResponse(exchange, 401, String.format(
                    "{\"success\":false,\"message\":\"%s\"}", result.getMessage()
                ));
            }

        } catch (Exception e) {
            System.err.println("Login error: " + e.getMessage());
            sendResponse(exchange, 500, "{\"success\":false,\"message\":\"Login failed\"}");
        }
    }

    /**
     * Handles user logout (simple implementation)
     */
    private void handleLogout(HttpExchange exchange) throws IOException {
        // In a real implementation, you would invalidate the session token
        // For now, we'll just return success
        sendResponse(exchange, 200, "{\"success\":true,\"message\":\"Logout successful\"}");
    }

    /**
     * Reads the request body as a string
     */
    private String readRequestBody(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        is.close();
        return body;
    }

    /**
     * Parses simple JSON body into a Map
     */
    private Map<String, String> parseJsonBody(String json) {
        Map<String, String> data = new HashMap<>();
        
        // Simple JSON parsing (for educational purposes)
        // In production, use a proper JSON library
        json = json.trim();
        if (json.startsWith("{") && json.endsWith("}")) {
            json = json.substring(1, json.length() - 1);
            
            String[] pairs = json.split(",");
            for (String pair : pairs) {
                String[] keyValue = pair.split(":", 2);
                if (keyValue.length == 2) {
                    String key = keyValue[0].trim().replace("\"", "");
                    String value = keyValue[1].trim().replace("\"", "");
                    data.put(key, value);
                }
            }
        }
        
        return data;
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
