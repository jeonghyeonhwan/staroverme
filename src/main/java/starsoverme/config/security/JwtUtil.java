package starsoverme.config.security;
// 작성자 : 박도영, 작성일 : 2026-12-19, 수정일 : 2026-12-20

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;

// 토큰 발급/검증 메서드 작성
@Slf4j
@Component
public class JwtUtil {
    private final SecretKey key;
    private final long expiration;
    private final long refreshExpiration;

    // application.yaml 에서 데이터 주입
    public JwtUtil(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration}") long expiration,
            @Value("${jwt.refreshExpiration}") long refreshExpiration
    ) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
        this.refreshExpiration = refreshExpiration;
    }

    // 리프레시 토큰 발급 메서드
    public String generateRefreshToken(Long userId) {
        log.info("[JWT] 리프레시 토큰 생성");
        return Jwts.builder()
                .subject(userId.toString())
                .claim("type", "refresh")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + refreshExpiration))
                .signWith(key)
                .compact();
    }

    // 토큰을 HttpOnly 쿠키로 감싸는 메서드
    public ResponseCookie createRefreshTokenCookie(String token) {
        return ResponseCookie.from("refreshToken", token)
                .httpOnly(true)
                .secure(false)        // 배포(HTTPS) 시 true
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofMillis(refreshExpiration))
                .build();
    }

    // 로그아웃용 : 같은 이름의 쿠키를 maxAge 0 으로 덮어써 브라우저에서 삭제
    public ResponseCookie deleteRefreshTokenCookie() {
        log.info("[JWT] 리프레시 토큰 삭제");

        return ResponseCookie.from("refreshToken", "")
                .httpOnly(true)
                .secure(false)        // 배포(HTTPS) 시 true
                .sameSite("Lax")
                .path("/")
                .maxAge(0)
                .build();
    }
    // ------------------------------------------------------

    // 액세스 토큰 발급 메서드
    public String generateToken(Long userId, String role) {
        log.info("[JWT] 액세스 토큰 생성");
        return Jwts.builder()
                .subject(userId.toString())
                .claim("role", role)
                .claim("type", "access")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key)
                .compact();
    }

    // 토큰을 HttpOnly 쿠키로 감싸는 메서드
    public ResponseCookie createAccessTokenCookie(String token) {
        return ResponseCookie.from("accessToken", token)
                .httpOnly(true)
                .secure(false)        // 배포(HTTPS) 시 true
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofMillis(expiration))
                .build();
    }

    // 로그아웃용 : 같은 이름의 쿠키를 maxAge 0 으로 덮어써 브라우저에서 삭제
    public ResponseCookie deleteAccessTokenCookie() {
        log.info("[JWT] 액세스 토큰 삭제");
        return ResponseCookie.from("accessToken", "")
                .httpOnly(true)
                .secure(false)        // 배포(HTTPS) 시 true
                .sameSite("Lax")
                .path("/")
                .maxAge(0)
                .build();
    }

    // 토큰 검증 메서드 | type = "access", "refresh"
    public Claims validateToken(String token, String type) {
        log.info("[JWT] 토큰 검증");
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        if (type != null && !type.equals(claims.get("type", String.class))) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN);
        }
        return claims;
    }
}
