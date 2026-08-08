package com.judge.controller;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/**
 * ApiServer starts an HTTP server on port 8080.
 * It listens for requests from the frontend and routes them.
 *
 * Routes:
 *   POST /api/register           -> user registration
 *   POST /api/login              -> user login
 *   POST /api/logout             -> user logout
 *   GET  /api/questions          -> returns all questions as JSON
 *   GET  /api/questions/{id}     -> returns one question
 *   GET  /api/hint/{questionId}  -> returns video hint for question
 *   GET  /api/questions/difficulty/{level} -> returns questions by difficulty
 *   GET  /api/leaderboard        -> returns full leaderboard
 *   GET  /api/leaderboard/top/{limit} -> returns top N entries
 *   GET  /api/leaderboard/user/{userId} -> returns user's leaderboard entry
 *   GET  /api/leaderboard/stats  -> returns leaderboard statistics
 *   POST /api/submit             -> body: {"questionId":2,"code":"..."}
 *                                   returns verdict
 */
public class ApiServer {

    private static JudgeController controller = new JudgeController();

    /**
     * Start the HTTP server. Call this from Main.java.
     */
    public static void startServer() throws Exception {

        // Create server on port 8080, backlog 0 means use default queue
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Register URL paths to handler methods
        server.createContext("/api/register", new AuthHandler());
        server.createContext("/api/login", new AuthHandler());
        server.createContext("/api/logout", new AuthHandler());
        server.createContext("/api/questions", new QuestionHandler());
        server.createContext("/api/hint", new QuestionHandler());
        server.createContext("/api/leaderboard", new LeaderboardHandler());
        server.createContext("/api/user", new UserStatsHandler());
        server.createContext("/api/submit", new SubmitHandler());

        // Use default executor (handles one request at a time — fine for demo)
        server.setExecutor(null);
        server.start();

        System.out.println("========================================");
        System.out.println("Server started at http://localhost:8080");
        System.out.println("Open index.html in your browser to use the judge.");
        System.out.println("========================================");
    }

    /**
     * Handles GET /api/questions and GET /api/questions/{id}
     */
    static class QuestionsHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {

            // Add CORS headers — needed so browser can call this from index.html
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Content-Type", "application/json");

            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                // Browser sends OPTIONS preflight — just reply OK
                exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST");
                exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
                exchange.sendResponseHeaders(200, -1);
                return;
            }

            if (!"GET".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "{\"success\":false,\"message\":\"Method not allowed\"}");
                return;
            }

            // Figure out if URL is /api/questions or /api/questions/2
            String path = exchange.getRequestURI().getPath();
            String[] parts = path.split("/");
            // parts = ["", "api", "questions"] or ["", "api", "questions", "2"]

            if (parts.length == 3) {
                // /api/questions — return all questions
                String json = controller.getAllQuestions();
                sendResponse(exchange, 200, json);

            } else if (parts.length == 4) {
                // /api/questions/2 — return question with id=2
                try {
                    int questionId = Integer.parseInt(parts[3]);
                    String json = controller.getQuestionById(questionId);
                    sendResponse(exchange, 200, json);
                } catch (NumberFormatException e) {
                    sendResponse(exchange, 400, "{\"success\":false,\"message\":\"Invalid question ID\"}");
                }

            } else {
                sendResponse(exchange, 404, "{\"success\":false,\"message\":\"Not found\"}");
            }
        }
    }

    /**
     * Handles POST /api/submit
     * Reads JSON body: {"questionId": 2, "code": "public class Temp {...}"}
     * Returns: {"success":true,"data":{"verdict":"Accepted",...}}
     */
    static class SubmitHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {

            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Content-Type", "application/json");

            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST");
                exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
                exchange.sendResponseHeaders(200, -1);
                return;
            }

            if (!"POST".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "{\"success\":false,\"message\":\"Use POST method\"}");
                return;
            }

            // Read the request body
            InputStream is = exchange.getRequestBody();
            String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            is.close();

            // Parse questionId and code from the JSON body manually
            try {
                int questionId = parseIntFromJson(body, "questionId");
                String code    = parseStringFromJson(body, "code");

                if (code == null || code.trim().isEmpty()) {
                    sendResponse(exchange, 400, "{\"success\":false,\"message\":\"Code is empty\"}");
                    return;
                }

                System.out.println("Received submission for question " + questionId);

                // Call the controller to judge the code
                String result = controller.submitCode(questionId, code);
                sendResponse(exchange, 200, result);

            } catch (Exception e) {
                System.out.println("Error parsing request: " + e.getMessage());
                sendResponse(exchange, 400, "{\"success\":false,\"message\":\"Bad request format\"}");
            }
        }
    }

    /**
     * Helper: send JSON response back to the browser.
     */
    static void sendResponse(HttpExchange exchange, int statusCode, String jsonBody) throws IOException {
        byte[] bytes = jsonBody.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    /**
     * Helper: extract an integer value from a JSON string.
     * Example: parseIntFromJson("{\"questionId\":2}", "questionId") -> 2
     */
    static int parseIntFromJson(String json, String key) {
        String search = "\"" + key + "\":";
        int start = json.indexOf(search) + search.length();
        int end = start;
        while (end < json.length() && Character.isDigit(json.charAt(end))) {
            end++;
        }
        return Integer.parseInt(json.substring(start, end).trim());
    }

    /**
     * Helper: extract a string value from a JSON string.
     * Example: parseStringFromJson("{\"code\":\"hello\"}", "code") -> "hello"
     * Handles escaped characters inside the string.
     */
    static String parseStringFromJson(String json, String key) {
        String search = "\"" + key + "\":\"";
        int start = json.indexOf(search);
        if (start == -1) return null;
        start += search.length();

        StringBuilder result = new StringBuilder();
        int i = start;
        while (i < json.length()) {
            char c = json.charAt(i);
            if (c == '\\' && i + 1 < json.length()) {
                // Handle escape sequences like \n, \", \\
                char next = json.charAt(i + 1);
                if (next == 'n')       result.append('\n');
                else if (next == '"')  result.append('"');
                else if (next == '\\') result.append('\\');
                else if (next == 't')  result.append('\t');
                else                   result.append(next);
                i += 2;
            } else if (c == '"') {
                break; // end of the string value
            } else {
                result.append(c);
                i++;
            }
        }
        return result.toString();
    }
}
