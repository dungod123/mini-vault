package com.vault.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.vault.model.User;

import java.util.Date;

public class JwtUtil {
    // Khóa bí mật dùng để ký và kiểm tra JWT (Cố tình đặt đơn giản để lát nữa tập brute-force nhé!)
    private static final String SECRET_KEY = "super-secret-key";   //chi server biet, neu hecker biet se co the gia mao bat ki ai
    private static final Algorithm ALGORITHM = Algorithm.HMAC256(SECRET_KEY);    //secret Key + thuat toan Bam = ko the reverse
    private static final long EXPIRATION_TIME_MS = 3600 * 1000; // Hết hạn sau 1 giờ

    // 1. Tạo JWT thật từ thông tin User
    //Khi user gửi correct username/password ở cửa /login, hàm này sẽ ghép 3 mảnh lại thành một chuỗi dạng AAAAA.BBBBB.CCCCC
    public static String generateToken(User user) {
        return JWT.create()
                .withSubject(String.valueOf(user.id)) // 1.Lưu userId vào trường chuẩn "sub"
                .withClaim("username", user.username) //2. Lưu thêm username
                .withClaim("role", user.role)         //3. Lưu quyền ("USER" hoặc "ADMIN")
                .withIssuedAt(new Date())                   //thoi diem phat hanh
                .withExpiresAt(new Date(System.currentTimeMillis() + EXPIRATION_TIME_MS))
                .sign(ALGORITHM);                           //ki ten  dong dau = secret key
    }
//    Phần 1 (Header): Thư viện tự động tạo ngầm bên dưới, ghi chú rằng "Đây là thẻ JWT, được ký bằng thuật toán HS256".
//
//    Phần 2 (Payload — Các dòng .withSubject, .withClaim): Là ruột của tấm thẻ, chứa dữ liệu công khai về bạn (id, username, role, exp). ⚠️ Cực kỳ quan trọng: Phần này chỉ được mã hóa Base64 chứ không hề bí mật — bất kỳ ai nhặt được token đều có thể giải mã để đọc được bạn là ai!
//
//    Phần 3 (Signature — Dòng .sign(ALGORITHM)): Đây mới là linh hồn bảo mật! Thư viện lấy Header + Payload + SECRET_KEY đem băm qua hàm SHA-256 để tạo ra một đoạn mã chữ ký đính ở cuối cùng. 🛡️



    // 2. Xác thực chữ ký & giải mã JWT (Sẽ ném lỗi nếu token giả mạo hoặc hết hạn)
    public static DecodedJWT verifyToken(String token) throws JWTVerificationException {
        JWTVerifier verifier = JWT.require(ALGORITHM).build();
        return verifier.verify(token);
    }
    //Tính lại chữ ký: Nó tách lấy Header và Payload từ token khách gửi lên, rồi tự tay dùng SECRET_KEY của server băm lại một lần nữa.
    //
    //So khớp dấu mộc: Nó đem chữ ký vừa tự tính so sánh với phần Signature nằm ở đuôi token của khách:
}