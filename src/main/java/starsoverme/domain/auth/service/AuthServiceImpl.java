package starsoverme.domain.auth.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import starsoverme.domain.auth.converter.AuthConverter;
import starsoverme.domain.auth.dto.AuthRegisterRequest;
import starsoverme.domain.auth.dto.AuthRegisterResponse;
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
    public AuthRegisterResponse signup(AuthRegisterRequest reqDto) {
        try {
            // email 중복 여부 확인
            

            // 비빌번호 해싱 및 Entity 화
            String hashPassword = passwordEncoder.encode(reqDto.getPassword());
            AuthEntity entity = AuthConverter.toEntity(reqDto);
            entity.changePassword(hashPassword);

            authRepository.save(entity);
            log.info("[회원가입 성공] 회원 id : {}, email : {}, nickname : {}, 생성일 : {}, ",
                    entity.getUserId(), entity.getEmail(), entity.getNickname(), entity.getCreatedAt());

            return AuthConverter.toAuthRegisterResp(entity);
        } catch (Exception e) {
            e.printStackTrace();
            log.info("회원가입 중 오류 발생");
        }
        return null;
    }
}
