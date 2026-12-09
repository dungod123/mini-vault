package com.vault.handler;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.vault.model.User;
import com.vault.security.JwtUtil;
import com.vault.service.VaultService;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class LoginHandler implements HttpHandler {
    private final VaultService vaultService;
    private final Gson gson = new Gson();

    public LoginHandler(VaultService vaultService) {
        this.vaultService = vaultService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // Bước 1: Kiểm tra đúng HTTP Method (chỉ nhận POST)
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, Map.of("error", "Chi ho tro POST thoi nha!"));
            return;
        }

        // Bước 2: Đọc JSON từ Request Body và biến thành Object User
        InputStreamReader reader = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8);
        User loginReq = gson.fromJson(reader, User.class);

        // Bước 3: Gọi xuống tầng Service để xử lý nghiệp vụ
        User validUser = vaultService.authenticate(loginReq.username, loginReq.password);

        // Bước 4: Trả kết quả về cho Client kèm Status Code phù hợp
        if (validUser != null) {
            String realJwt = JwtUtil.generateToken(validUser); //jwt token

            sendJson(exchange, 200, Map.of(
                    "message", "Dang nhap thanh cong!",
                    "token", realJwt
            ));
        } else {
            sendJson(exchange, 401, Map.of("error", "Sai tai khoan hoac mat khau roi!"));
        }
    }

    // Hàm tiện ích dùng chung để gửi JSON Response gọn gàng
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