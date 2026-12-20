package starsoverme.domain.auth.service;

import ch.qos.logback.core.spi.ErrorCodes;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import starsoverme.domain.auth.converter.AuthConverter;
import starsoverme.domain.auth.dto.AuthRegisterRequest;
import starsoverme.domain.auth.dto.AuthRegisterResponse;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.exceptions.AuthBusinessException;
import starsoverme.exceptions.AuthErrorCode;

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
    public AuthRegisterResponse signup(AuthRegisterRequest reqDto) {
        // email 중복 여부 확인
        if (authRepository.existsByEmail(reqDto.getEmail())) {
            throw new AuthBusinessException(AuthErrorCode.DUPLICATE_EMAIL);
        }

        // 비빌번호 해싱 및 Entity변환
        String hashPassword = passwordEncoder.encode(reqDto.getPassword());
        AuthEntity entity = AuthConverter.toEntity(reqDto);
        entity.changePassword(hashPassword);

        authRepository.save(entity);
        log.info("[회원가입 성공] 회원 id : {}, email : {}, nickname : {}, 생성일 : {}, ",
                entity.getUserId(), entity.getEmail(), entity.getNickname(), entity.getCreatedAt());

        return AuthConverter.toAuthRegisterResp(entity);
            
    }
}
