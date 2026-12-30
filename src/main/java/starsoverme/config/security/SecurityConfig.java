package starsoverme.config.security;
// 작성자 : 박도영, 작성일 : 2026-12-19, 수정일 : 2026-12-20

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.util.UriUtils;
import starsoverme.domain.auth.repository.RefreshTokenRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtUtil jwtUtil;
    private final RefreshTokenRepository refreshTokenRepository;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) {

        JwtFilter jwtFilter = new JwtFilter(
                jwtUtil,
                refreshTokenRepository
        );

        // Role = FREE 무료회원/PREMIUM 유료회원/ADMIN 관리자
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.ASYNC)
                        .permitAll()
                        .requestMatchers("/admin/**", "/api/admin/**")
                        .hasRole("ADMIN")   // 관리자 화면/api
                        .requestMatchers("/actuator/prometheus")
                        .permitAll()    // 모니터링 (9091 포트, 서버 안에서만 접속)
                        .requestMatchers("/css/**", "/js/**")
                        .permitAll()    // css, js 파일 허용
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**")
                        .permitAll()    // TODO 배포 시 제거 swagger
                        .requestMatchers(
                                "/",
                                "/api/users", "/api/login", "/api/email-verifications/**",
                                "/signup", "/login")
                        .permitAll()    // 비회원 화면
                        // TODO 아래에 추가되는 외부AP 적용 예정
                        .requestMatchers(HttpMethod.GET,
                                "/api/map/**", "/api/posts/**", "/api/light-pollution/**",
                                "/api/observation-spots", "/api/users/{userId:\\d+}/**",
                                "/api/observation-index/*", "/api/weather/*",
                                "/spots", "/spots/*",
                                "/api/observation-spots/{spotId:\\d+}", "/api/observation-spots/{spotId:\\d+}/nearby-posts",
                                "/subscription/**", "/map",
                                "/map/*", "/mypage/**",
                                "/images/**", "/posts/**",
                                "/uploads/**", "/users/{userId:\\d+}")
                        .permitAll()    // 비회원 GET API 요청
                        .requestMatchers(HttpMethod.POST,
                                "/api/logout")
                        .permitAll()
                        .anyRequest().authenticated()   // 나머지 요청 = 인증 필요
                ).addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((request, response, ex) -> handleGuest(request, response))    // 비로그인
                        .accessDeniedHandler((request, response, ex) -> handleForbidden(request, response))); // 관리자 아님
        return http.build();
    }

    // 비로그인 : 화면은 로그인으로 이동(로그인하면 원래 화면으로), API는 401
    private void handleGuest(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String accept = request.getHeader("Accept");
        boolean page = HttpMethod.GET.matches(request.getMethod())
                && !isApi(request)
                && accept != null && accept.contains("text/html");
        if (!page) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            return;
        }
        String query = request.getQueryString();
        String path = request.getRequestURI() + (query == null ? "" : "?" + query);
        response.sendRedirect("/login?redirect=" + UriUtils.encode(path, StandardCharsets.UTF_8));
    }

    // 권한 없음 : 화면은 메인으로 이동, API는 403 (이동시키면 화면에서 성공으로 착각함)
    private void handleForbidden(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (isApi(request)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            return;
        }
        response.sendRedirect("/");
    }

    private boolean isApi(HttpServletRequest request) {
        return request.getRequestURI().startsWith("/api/");
    }

}
