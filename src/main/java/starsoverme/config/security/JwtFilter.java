package starsoverme.config.security;
// 작성자 : 박도영, 작성일 : 2026-12-19, 수정일 : 2026-12-20

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {
    private final JwtUtil jwtUtil;


    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // 1. 쿠키에서 accessToken, refreshToken 찾기
        String accessToken = null;
        String refreshToken = null;
        if (request.getCookies() != null) {
            for (Cookie c : request.getCookies()) {
                if ("accessToken".equals(c.getName())) {
                    accessToken = c.getValue();
                }
                if ("refreshToken".equals(c.getName())) {
                    refreshToken = c.getValue();
                }
            }
        }
        // 2. AT 검증=만료 && RT 보유 => RT검증/AT 재발급
        if (!authenticateByAccessToken(accessToken)) {
            if (refreshToken != null) {
                reissueAccessToken(refreshToken, response);
            }

        }

        filterChain.doFilter(request, response);
    }

    // AT 검증 + 로그인 정보 저장
    private boolean authenticateByAccessToken(String accessToken) {
        if (accessToken == null) {
            return false;
        }
        try {
            Claims claims = jwtUtil.validateToken(accessToken);
            setAuthentication(Long.valueOf(claims.getSubject()), claims.get("role", String.class));
            return true;
        } catch (JwtException e) {
            return false;
        }
    }

    // RT 검증=유효 => AT 재발급 + 로그인 정보 저장
    private void reissueAccessToken(String refreshToken, HttpServletResponse response) {

    }

    // 토큰의 내용을 Spring Security 에 등록
    private void setAuthentication(Long userId, String role) {
        var auth = new UsernamePasswordAuthenticationToken(
                userId,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + role)));
        SecurityContextHolder.getContext().setAuthentication(auth);
    }
}
