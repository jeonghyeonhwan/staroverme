package starsoverme.config.security;
// 작성자 : 박도영, 작성일 : 2026-12-19, 수정일 : 2026-12-20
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
    )
            throws ServletException, IOException {
        // 1. 쿠키에서 accessToken 찾기
        String token = null;
        if (request.getCookies() != null) {
            for (Cookie c : request.getCookies()) {
                if ("accessToken".equals(c.getName())) token = c.getValue();
            }
        }

        if (token != null) {
            try {
                var claims = jwtUtil.validateToken(token);
                Long userId = Long.valueOf(claims.getSubject());   // 2. 35줄: username → userId
                String role = claims.get("role", String.class);

                var auth = new UsernamePasswordAuthenticationToken(userId,
                        null,   // 3. principal = userId
                        List.of(new SimpleGrantedAuthority("ROLE_" + role)));
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (JwtException e) {
                // 4. 만료·위조 토큰 → 인증 없이 통과 (비로그인 취급)
                SecurityContextHolder.clearContext();
            }
        }


        filterChain.doFilter(request, response);
    }
}
