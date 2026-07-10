package com.typingtest.server;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.typingtest.dao.ResultDAO;
import com.typingtest.dao.UserDAO;
import com.typingtest.model.TypingResult;
import com.typingtest.model.User;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

public class APIServer {

    private static int    loggedInUserId   = 0;
    private static String loggedInUsername = "";
    private static final Gson gson = new Gson();
    private static HttpServer server = null;

    public static void setLoggedInUser(
            int id, String username) {
        loggedInUserId   = id;
        loggedInUsername = username;
    }

    public static void start() throws IOException {

        // port 9090 — Oracle uses 8080
        server = HttpServer.create(
                new InetSocketAddress(9090), 0);

        // ── POST /save-result ─────────────────────────────
        server.createContext("/save-result",
                exchange -> {
                    addCors(exchange);
                    if ("OPTIONS".equals(
                            exchange.getRequestMethod())) {
                        exchange.sendResponseHeaders(204, -1);
                        return;
                    }
                    if ("POST".equals(
                            exchange.getRequestMethod())) {
                        String body = new String(
                                exchange.getRequestBody()
                                        .readAllBytes(),
                                StandardCharsets.UTF_8);
                        TypingResult result = gson.fromJson(
                                body, TypingResult.class);
                        result.setUserId(loggedInUserId);
                        boolean ok = new ResultDAO().save(result);
                        sendJson(exchange, ok
                                ? "{\"status\":\"saved\"}"
                                : "{\"status\":\"error\"}");
                    }
                });

        // ── GET /leaderboard ──────────────────────────────
        server.createContext("/leaderboard",
                exchange -> {
                    addCors(exchange);
                    List<Map<String, Object>> lb =
                            new ResultDAO().getLeaderboard();
                    sendJson(exchange, gson.toJson(lb));
                });

        // ── GET /my-results ───────────────────────────────
        server.createContext("/my-results",
                exchange -> {
                    addCors(exchange);
                    List<TypingResult> history =
                            new ResultDAO().getUserHistory(
                                    loggedInUserId);
                    sendJson(exchange, gson.toJson(history));
                });

        // ── GET /me ───────────────────────────────────────
        server.createContext("/me", exchange -> {
            addCors(exchange);
            String level = new ResultDAO()
                    .predictSkillLevel(loggedInUserId);
            String json =
                    "{\"userId\":"       + loggedInUserId   +
                            ",\"username\":\""   + loggedInUsername +
                            "\",\"skillLevel\":\"" + level + "\"}";
            sendJson(exchange, json);
        });

        // ── POST /web-register ────────────────────────────
        server.createContext("/web-register",
                exchange -> {
                    addCors(exchange);
                    if ("OPTIONS".equals(
                            exchange.getRequestMethod())) {
                        exchange.sendResponseHeaders(204, -1);
                        return;
                    }
                    String body = new String(
                            exchange.getRequestBody().readAllBytes(),
                            StandardCharsets.UTF_8);
                    JsonObject json = gson.fromJson(
                            body, JsonObject.class);
                    String username =
                            json.get("username").getAsString();
                    String email =
                            json.get("email").getAsString();
                    String password =
                            json.get("password").getAsString();
                    boolean ok = new UserDAO().register(
                            new User(username, email, password));
                    sendJson(exchange, ok
                            ? "{\"status\":\"ok\"}"
                            : "{\"status\":\"duplicate\"}");
                });

        // ── POST /web-login ───────────────────────────────
        server.createContext("/web-login",
                exchange -> {
                    addCors(exchange);
                    if ("OPTIONS".equals(
                            exchange.getRequestMethod())) {
                        exchange.sendResponseHeaders(204, -1);
                        return;
                    }
                    String body = new String(
                            exchange.getRequestBody().readAllBytes(),
                            StandardCharsets.UTF_8);
                    JsonObject json = gson.fromJson(
                            body, JsonObject.class);
                    String email =
                            json.get("email").getAsString();
                    String password =
                            json.get("password").getAsString();
                    User user = new UserDAO().login(
                            email, password);
                    if (user != null) {
                        setLoggedInUser(
                                user.getId(), user.getUsername());
                        sendJson(exchange,
                                "{\"status\":\"ok\"," +
                                        "\"username\":\"" +
                                        user.getUsername() + "\"}");
                    } else {
                        sendJson(exchange,
                                "{\"status\":\"fail\"}");
                    }
                });

        server.setExecutor(null);
        server.start();
        System.out.println(
                "[Server] Running on http://localhost:9090");
    }

    public static void stop() {
        if (server != null) server.stop(0);
    }

    private static void addCors(HttpExchange e) {
        e.getResponseHeaders().add(
                "Access-Control-Allow-Origin",  "*");
        e.getResponseHeaders().add(
                "Access-Control-Allow-Methods",
                "GET, POST, OPTIONS");
        e.getResponseHeaders().add(
                "Access-Control-Allow-Headers",
                "Content-Type");
    }

    private static void sendJson(
            HttpExchange exchange, String json)
            throws IOException {
        exchange.getResponseHeaders()
                .set("Content-Type", "application/json");
        byte[] bytes = json.getBytes(
                StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os =
                     exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}