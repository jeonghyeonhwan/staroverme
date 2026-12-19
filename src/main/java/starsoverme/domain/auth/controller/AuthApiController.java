package starsoverme.domain.auth.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.auth.config.JwtUtil;
import starsoverme.domain.auth.converter.AuthConverter;
import starsoverme.domain.auth.dto.AuthLoginRequest;
import starsoverme.domain.auth.dto.AuthLoginResponse;
import starsoverme.domain.auth.dto.AuthRegisterRequest;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.service.AuthServiceImpl;

@Slf4j
@RestController
public class AuthApiController {
    private final AuthServiceImpl authService;
    private final JwtUtil jwtUtil;

    public AuthApiController(
            AuthServiceImpl authService,
            JwtUtil jwtUtil
    ) {
        this.authService = authService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/api/login")
    public AuthLoginResponse login(@RequestBody AuthLoginRequest reqDto) {
        log.info("[로그인 요청 확인] email : {}", reqDto.getEmail());
        // 유효성 검사


        // Service 검증
        AuthEntity entity = authService.isRegister(reqDto);

        // Token 발급
        String accessToken = jwtUtil.generateToken(entity.getUserId().toString(), entity.getRole());

        AuthLoginResponse resp = AuthConverter.toLoginRespDto(entity, accessToken);

        return resp;
    }

    @PostMapping("/api/signup")
    public void signup(@RequestBody AuthRegisterRequest reqDto) {
        log.info("[회원가입 요청 확인] email : {}, nickname : {}", reqDto.getEmail(), reqDto.getNickname());
        AuthEntity entity = AuthConverter.toEntity(reqDto);

        entity.changePassword(authService.passwordEncode(entity.getPassword()));
        AuthEntity resp = authService.create(entity);
        log.info("[회원가입 성공] 회원 id : {}, email : {}, nickname : {}, 생성일 : {}, ",
                resp.getUserId(), resp.getEmail(), resp.getNickname(), resp.getCreatedAt());
    }

}
