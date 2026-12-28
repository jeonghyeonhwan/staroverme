package starsoverme.domain.auth.controller;
// 작성자 : 박도영, 작성일 : 2026-12-19, 수정일 : 2026-12-20

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.config.security.JwtUtil;
import starsoverme.domain.auth.converter.AuthConverter;
import starsoverme.domain.auth.dto.AuthLoginRequest;
import starsoverme.domain.auth.dto.AuthLoginResponse;
import starsoverme.domain.auth.dto.AuthRegisterRequest;
import starsoverme.domain.auth.dto.AuthRegisterResponse;
import starsoverme.domain.auth.dto.EmailCodeConfirmRequest;
import starsoverme.domain.auth.dto.EmailCodeSendRequest;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.service.AuthService;
import starsoverme.domain.auth.service.EmailVerificationService;

@Slf4j
@RestController
@RequiredArgsConstructor
public class AuthApiController {
    private final AuthService authService;
    private final JwtUtil jwtUtil;
    private final EmailVerificationService emailVerificationService;

    @PostMapping("/api/login")
    public ResponseEntity<AuthLoginResponse> login(@RequestBody @Valid AuthLoginRequest reqDto) {
        log.info("[로그인] 요청 확인 | email : {}", reqDto.getEmail());
        // Service 검증
        AuthEntity validatedUser = authService.validateUser(reqDto);

        // Token 발급
        String accessToken = jwtUtil.generateToken(validatedUser.getUserId(), validatedUser.getRole());
        log.info("[JWT] 액세스 토큰 발급 완료");
        String refreshToken = authService.issueRefreshToken(validatedUser);
        log.info("[JWT] 리프레시 토큰 발급 완료");
        AuthLoginResponse resp = AuthConverter.toLoginRespDto(validatedUser);
        ResponseCookie cookie = jwtUtil.createAccessTokenCookie(accessToken);
        log.info("[로그인] 로그인 처리 완료. 현재 토큰은 Cookie 에 저장되어있습니다.");
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .header(HttpHeaders.SET_COOKIE, jwtUtil.createRefreshTokenCookie(refreshToken).toString())
                .body(resp);
    }

    // 로그아웃 : accessToken 쿠키 삭제
    // TODO Refresh Token 구현 후 DB 에 저장된 토큰도 삭제
    @PostMapping("/api/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = "refreshToken", required = false) String refreshToken
    ) {
        authService.deleteRefreshToken(refreshToken);
        log.info("[로그아웃] 쿠키의 AccessToken, refresh Token 삭제");
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, jwtUtil.deleteAccessTokenCookie().toString())
                .header(HttpHeaders.SET_COOKIE, jwtUtil.deleteRefreshTokenCookie().toString())
                .build();
    }

    // 회원가입 인증 코드 발송 (박도영 2026-12-28)
    @PostMapping("/api/email-verifications")
    public ResponseEntity<Void> sendEmailCode(@RequestBody @Valid EmailCodeSendRequest reqDto) {
        emailVerificationService.sendCode(reqDto.getEmail());
        return ResponseEntity.noContent().build();
    }

    // 회원가입 인증 코드 확인 (박도영 2026-12-28)
    @PostMapping("/api/email-verifications/confirm")
    public ResponseEntity<Void> confirmEmailCode(@RequestBody @Valid EmailCodeConfirmRequest reqDto) {
        emailVerificationService.confirmCode(reqDto.getEmail(), reqDto.getCode());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/users")
    public ResponseEntity<AuthRegisterResponse> signup(@RequestBody @Valid AuthRegisterRequest reqDto) {
        // 입력값 검증 : @Valid 가 AuthRegisterRequest 의 규칙(이메일 형식, 비밀번호 8자 이상, 닉네임 2~12자)을 검사
        // 규칙 위반 시 이 메서드에 들어오기 전에 MethodArgumentNotValidException(400) 발생
        log.info("[회원가입] 요청 확인 | email : {}, nickname : {}", reqDto.getEmail(), reqDto.getNickname());

        // 회원가입 처리
        AuthRegisterResponse resp = authService.createUser(reqDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(resp);
    }

}
