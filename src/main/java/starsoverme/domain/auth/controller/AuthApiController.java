package starsoverme.domain.auth.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.auth.config.JwtUtil;
import starsoverme.domain.auth.converter.AuthConverter;
import starsoverme.domain.auth.dto.AuthLoginRequest;
import starsoverme.domain.auth.dto.AuthRegisterRequest;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.service.AuthServiceImpl;

@Slf4j
@RestController
public class AuthApiController {
    private final AuthServiceImpl authService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthApiController(
            AuthServiceImpl authService,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil
    ) {
        this.authService = authService;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public String login(@RequestBody AuthLoginRequest reqDto) {
        // 회원 DB 검증 : 회원 존재 유무 - password 확인
        authService.findByEmail(reqDto.getEmail());


        // Token 발급
        return jwtUtil.generateToken(reqDto.getEmail(), reqDto.getRole().name());
    }

    @PostMapping("/api/signup")
    public void signup(@RequestBody AuthRegisterRequest reqDto) {
        log.info("[회원가입 요청 확인] email : {}, nickname : {}", reqDto.getEmail(), reqDto.getNickname());
        // dto -> Entity
        AuthEntity entity = AuthConverter.toEntity(reqDto);

        // biz
        entity.changePassword(passwordEncoder.encode(entity.getPassword()));
        AuthEntity resp = authService.create(entity);
        log.info("[회원가입 성공] 회원 id : {}, email : {}, nickname : {}, 생성일 : {}, ",
                resp.getUserId(), resp.getEmail(), resp.getNickname(), resp.getCreatedAt());
    }

}
