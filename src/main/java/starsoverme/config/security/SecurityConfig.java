package starsoverme.config.security;
// 작성자 : 박도영, 작성일 : 2026-12-19, 수정일 : 2026-12-20

import jakarta.servlet.DispatcherType;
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
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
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
                        .dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.ASYNC)
                        .permitAll()
                        .requestMatchers("/admin/**", "/api/admin/**")
                        .hasRole("ADMIN")   // 관리자 화면/api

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
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))    // 비로그인 → 401
                        .accessDeniedHandler((request, response, ex) -> response.sendRedirect("/"))); // 관리자 아님 → 메인;
        return http.build();
    }

}
