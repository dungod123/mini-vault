package com.vault.handler;
//thực hành Role-Based Authorization (Phân quyền dựa trên Role nằm trong JWT).

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.vault.security.JwtUtil;
import com.vault.service.VaultService;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class AdminHandler implements HttpHandler {
    Gson gson = new Gson();
    VaultService vaultService;
    public AdminHandler(VaultService vaultService){this.vaultService = vaultService;}

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if ("GET".equalsIgnoreCase(exchange.getRequestMethod())){
            String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")){
                sendJson(exchange,401, Map.of("error","khong co token/ sai dinh dang header"));
                return;
            }
            String token = authHeader.substring(7);

            String currentUserRole;
            try{
                DecodedJWT jwt = JwtUtil.verifyToken(token);
                currentUserRole = jwt.getClaim("role").asString();
            }
            catch (JWTVerificationException e){
                sendJson(exchange,401, Map.of("Unauthorized","fake token / expired"));
                return;
            }
            if (!"ADMIN".equals(currentUserRole)){
                sendJson(exchange,403,Map.of("error","ONLY ADMIN"));
                return;
            }
            sendJson(exchange,200,vaultService.getAllUsers());
        }
        else {
            sendJson(exchange, 405, Map.of("error", "Chi ho tro GET thoi nha!"));
        }
    }
    private void sendJson(HttpExchange exchange, int statusCode, Object data) throws IOException {
        String jsonResponse = gson.toJson(data);
        byte[] bytes = jsonResponse.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

}
