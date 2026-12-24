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
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.entity.TokenEntity;
import starsoverme.domain.auth.repository.RefreshTokenRepository;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.io.IOException;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {
    private final JwtUtil jwtUtil;
    private final RefreshTokenRepository refreshTokenRepository;


    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // 1. 쿠키의 이름으로 accessToken, refreshToken 찾기. *쿠키 이름은 사용자가 변조 가능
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
                log.info("[JWT] Access Token 재발급 성공.");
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
            Claims claims = jwtUtil.validateToken(accessToken, "access");
            setAuthentication(Long.valueOf(claims.getSubject()), claims.get("role", String.class));
            return true;
        } catch (JwtException | BusinessException e) {
            return false;
        }
    }

    // RT 검증=유효 => AT 재발급 + 로그인 정보 저장
    private void reissueAccessToken(String refreshToken, HttpServletResponse response) {
        log.info("[JWT] Access Token 이 만료되었으므로, 재발급을 진행합니다.");
        try {
            jwtUtil.validateToken(refreshToken, "refresh");
        } catch (JwtException e) {
            return;
        }

        // DB에 존재하는 RT 값인지 검증
        TokenEntity savedToken =
                refreshTokenRepository.findByTokenValue(refreshToken)
                        .orElse(null);
        if (savedToken == null) {
            return;
        }

        // 해당 유저의 상태 검증
        Long userId = savedToken.getUser().getUserId();
        AuthEntity user = savedToken.getUser();

        if (!user.getStatus().equals("ACTIVE")) {
            throw new BusinessException(ErrorCode.NOT_ACTIVE);
        }
        log.info("[JWT] 유효한 Refresh Token 이 존재. 새로운 Access Token 발급");

        // 새로운 AT 발급
        String newToken = jwtUtil.generateToken(user.getUserId(), user.getRole());
        String newCookie = jwtUtil.createAccessTokenCookie(newToken).toString();
        response.addHeader(HttpHeaders.SET_COOKIE,
                newCookie);

        // 현재 처리 후 추가 검증 없이 로그인 처리
        setAuthentication(user.getUserId(), user.getRole());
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
