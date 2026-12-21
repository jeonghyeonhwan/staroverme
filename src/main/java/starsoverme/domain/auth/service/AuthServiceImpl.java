package starsoverme.domain.auth.service;
// 작성자 : 박도영, 작성일 : 2026-12-19, 수정일 : 2026-12-20

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import starsoverme.domain.auth.converter.AuthConverter;
import starsoverme.domain.auth.dto.AuthRegisterRequest;
import starsoverme.domain.auth.dto.AuthRegisterResponse;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthRepository authRepository;
    private final PasswordEncoder passwordEncoder;


    @Override
    public AuthRegisterResponse createUser(AuthRegisterRequest reqDto) {
        // email 중복 여부 확인
        if (authRepository.existsByEmail(reqDto.getEmail())) {
            throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
        }

        // 비밀번호 해싱 및 Entity변환
        String hashPassword = passwordEncoder.encode(reqDto.getPassword());
        AuthEntity entity = AuthConverter.toEntity(reqDto);
        entity.changePassword(hashPassword);

        authRepository.save(entity);
        log.info("[회원가입 성공] 회원 id : {}, email : {}, nickname : {}, 생성일 : {}",
                entity.getUserId(), entity.getEmail(), entity.getNickname(), entity.getCreatedAt());

        return AuthConverter.toAuthRegisterResponse(entity);

    }
}
