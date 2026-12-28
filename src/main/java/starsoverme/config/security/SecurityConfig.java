package starsoverme.config.security;
// 작성자 : 박도영, 작성일 : 2026-12-19, 수정일 : 2026-12-20

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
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

        // Role = FREE 무료회원/PREMIUM 유료회원/ADMIN 관리자
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/**") // TODO 기능 모두 구현 시 풀 예정
                        .permitAll()

                        .requestMatchers("/admin/**", "/api/admin/**")
                        .hasRole("ADMIN")

                        .requestMatchers("/map")
                        .hasAnyRole("PREMIUM", "ADMIN")

                        .requestMatchers("/css/**", "/js/**")
                        .permitAll()    // css, js 파일 허용
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**")
                        .permitAll()    // swagger
                        .requestMatchers(
                                "/",
                                "/api/users", "/api/login", "/api/email-verifications/**",
                                "/signup", "/login")
                        .permitAll()    // 비회원 화면 진입 경로
                        // TODO 아래에 추가되는 외부API 적용 예정
                        .requestMatchers(HttpMethod.GET,
                                "/posts/**", "/uploads/**",
                                "/users/{userId:\\d+}")
                        .permitAll()    // 비회원 화면 조회 요청
                        .requestMatchers(HttpMethod.GET,
                                "/api/map/**", "/api/posts/**", "/api/light-pollution/**",
                                "/api/observation-spots", "/api/users/{userId:\\d+}/**")
                        .permitAll()    // 비회원 API 조회 요청
                        .anyRequest().authenticated()   // 나머지 요청 = 인증 필요
                ).addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

}
