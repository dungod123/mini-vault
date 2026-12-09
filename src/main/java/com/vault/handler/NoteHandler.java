package com.vault.handler;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.vault.model.Note;
import com.vault.security.JwtUtil;
import com.vault.service.VaultService;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class NoteHandler implements HttpHandler {
    private final VaultService vaultService;
    private final Gson gson = new Gson();

    public NoteHandler(VaultService vaultService) {
        this.vaultService = vaultService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        //b1
//

        if ("POST".equalsIgnoreCase(exchange.getRequestMethod())){
            //theo chuan http, header dinh dang: Authorization: Bearer <jwt> ....
            String authHeader = exchange.getRequestHeaders().getFirst("Authorization");

            if (authHeader ==null || !authHeader.startsWith("Bearer ")){
                sendJson(exchange,401,Map.of("error","Ko co token / sai dinh dang Bearer"));
                return;
            }

            String token = authHeader.substring(7); //cat bo chu "Bearer"
            int currentUserId;
            try{
                DecodedJWT jwt = JwtUtil.verifyToken(token);
                currentUserId = Integer.parseInt(jwt.getSubject());
            }
            catch(JWTVerificationException e){
                sendJson(exchange, 401, Map.of("Unauthorized","token het han hoac gia mao"));
                return;
            }

            //b2
            InputStreamReader reader = new InputStreamReader(exchange.getRequestBody(),StandardCharsets.UTF_8);
            Note noteReq = gson.fromJson(reader,Note.class);

            //b3
            Note note = vaultService.addNote(currentUserId,noteReq.content);

            //b4
            if (note !=null){
                sendJson(exchange,201, note);
            }
        }
        else if ("GET".equalsIgnoreCase(exchange.getRequestMethod())){
            //endpoint URL se co dang: http://localhost:8080/notes?id=101

            String query = exchange.getRequestURI().getQuery(); //tra ve "id=101";
            if (query == null || !query.startsWith("id=")) {
                sendJson(exchange, 400, Map.of("error", "Thieu tham so ?id=... roi nha!"));
                return;
            }
            int noteId = Integer.parseInt(query.substring(3)); // Cắt bỏ chữ "id="
            Note note = vaultService.getNoteById(noteId);

            if (note == null) {
                sendJson(exchange, 404, Map.of("error", "Khong tim thay ghi chu nay!"));
                return;
            }

            //tra ve note voi id can tim
            sendJson(exchange, 200, note);

        }
        else{
            sendJson(exchange,405, Map.of("error","chi ho tro post"));
            return;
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
