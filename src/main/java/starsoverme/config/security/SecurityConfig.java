package starsoverme.config.security;
// 작성자 : 박도영, 작성일 : 2026-12-19, 수정일 : 2026-12-20

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import starsoverme.domain.auth.repository.RefreshTokenRepository;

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

        http.csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/users","/api/login", "/login", "/signup", "/","/auth/**")
                        .permitAll()    // 비회원 진입 가능 경로
                        .requestMatchers("/css/**", "/js/**")
                        .permitAll()    // css, js 파일 허용
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**")
                        .permitAll()    // swagger
                        .requestMatchers("/**")
                        .permitAll() // TODO 배포 전 삭제 필수) 개발 중 다른 파트 테스트 용
                        .anyRequest().authenticated()
                ).addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
//                .exceptionHandling(ex -> ex.authenticationEntryPoint((request, response, e) -> {  // TODO 일단 RT 필터링 작동 검사 후 사용
//                    if (request.getRequestURI().startsWith("/api/")) {
//                        response.sendError(HttpServletResponse.SC_UNAUTHORIZED);  // API는 401
//                    } else {
//                        response.sendRedirect("/login");                          // 화면은 로그인 페이지로
//                    }
//                }))
        ;
        return http.build();
    }

}
