package starsoverme.domain.auth.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import starsoverme.domain.auth.dto.AuthLoginRequest;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.repository.AuthRepository;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    private final AuthRepository authRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AuthServiceImpl(
            AuthRepository authRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.authRepository = authRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public AuthEntity create(AuthEntity authEntity) {
        return authRepository.save(authEntity);
    }

    @Override
    public AuthEntity isRegister(AuthLoginRequest Dto) {
        // 회원 존재 검증
        AuthEntity entity = authRepository.findByEmail(Dto.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("해당 이메일의 회원이 존재하지 않습니다"));

        // 비밀번호 검증
        if (passwordEncoder.matches(Dto.getPassword(), entity.getPassword())){
            log.info("[회원 email / password 요청] : 정상");
            return entity;
        } else {
            return null;
        }

    }

    @Override
    public String passwordEncode(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }
}
