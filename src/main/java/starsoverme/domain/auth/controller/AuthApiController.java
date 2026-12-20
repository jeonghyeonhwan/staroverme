package starsoverme.domain.auth.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.auth.config.JwtUtil;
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
    public ResponseEntity<AuthRegisterResponse> signup(@RequestBody AuthRegisterRequest reqDto) {
        // 입력값 검증


        log.info("[회원가입 요청 확인] email : {}, nickname : {}", reqDto.getEmail(), reqDto.getNickname());
        AuthRegisterResponse resp = authService.signup(reqDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(resp);
    }

}
