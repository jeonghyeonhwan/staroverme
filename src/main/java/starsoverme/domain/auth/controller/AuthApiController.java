package starsoverme.domain.auth.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.config.security.JwtUtil;
import starsoverme.domain.auth.dto.AuthRegisterRequest;
import starsoverme.domain.auth.dto.AuthRegisterResponse;
import starsoverme.domain.auth.service.AuthService;
import starsoverme.domain.auth.service.AuthServiceImpl;

@Slf4j
@RestController
public class AuthApiController {
    private final AuthService authService;
    private final JwtUtil jwtUtil;

    public AuthApiController(
            AuthServiceImpl authService,
            JwtUtil jwtUtil
    ) {
        this.authService = authService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/api/signup")
    public ResponseEntity<AuthRegisterResponse> signup(@RequestBody @Valid AuthRegisterRequest reqDto) {
        // 입력값 검증 : @Valid 가 AuthRegisterRequest 의 규칙(이메일 형식, 비밀번호 8자 이상, 닉네임 2~12자)을 검사
        // 규칙 위반 시 이 메서드에 들어오기 전에 MethodArgumentNotValidException(400) 발생
        log.info("[회원가입 요청 확인] email : {}, nickname : {}", reqDto.getEmail(), reqDto.getNickname());

        // Biz 로직
        AuthRegisterResponse resp = authService.signup(reqDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(resp);
    }

}
