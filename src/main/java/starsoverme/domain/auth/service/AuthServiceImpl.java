package starsoverme.domain.auth.service;
// 작성자 : 박도영, 작성일 : 2026-12-19, 수정일 : 2026-12-20

import io.jsonwebtoken.Claims;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import starsoverme.config.security.JwtUtil;
import starsoverme.domain.auth.converter.AuthConverter;
import starsoverme.domain.auth.dto.AuthLoginRequest;
import starsoverme.domain.auth.dto.AuthRegisterRequest;
import starsoverme.domain.auth.dto.AuthRegisterResponse;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.entity.TokenEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.auth.repository.RefreshTokenRepository;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthRepository authRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RefreshTokenRepository refreshTokenRepository;
    private final EmailVerificationService emailVerificationService;

    @Override
    @Transactional
    public void deleteRefreshToken(String refreshToken) {
        if (refreshToken != null) {
            refreshTokenRepository.deleteByTokenValue(refreshToken);
        }
    }

    public String getNickname(Long userId) {
        return authRepository.findById(userId)
                .map(AuthEntity::getDisplayNickname)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_USER));
    }

    @Override
    public String getEmail(Long userId) {
        return authRepository.findById(userId)
                .map(AuthEntity::getEmail)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_USER));
    }

    @Override
    public Map<Long, String> getNicknameMap(List<Long> userIdList) {
        if (userIdList.isEmpty()) {
            return Map.of();
        }
        return authRepository.findAllById(userIdList).stream()
                .collect(Collectors.toMap(AuthEntity::getUserId, AuthEntity::getDisplayNickname));
    }

    @Override
    public AuthEntity validateUser(AuthLoginRequest reqDto) {
        Optional<AuthEntity> entity = authRepository.findByEmail(reqDto.getEmail());
        // 존재하는 회원인지 확인(null)
        if (entity.isEmpty()) {
            checkWithdrawnUser(reqDto);
            throw new BusinessException(ErrorCode.NOT_FOUND_USER);
        }
        log.info("[회원검증] 존재하는 회원 확인 완료");
        // 비밀번호 유효한지 확인
        if (!passwordEncoder.matches(reqDto.getPassword(), entity.get().getPassword())) {
            throw new BusinessException(ErrorCode.BAD_PASSWORD);
        }
        log.info("[회원검증] 비밀번호 확인 완료");

        // 탈퇴 회원인지 확인
        if (Objects.equals(entity.get().getStatus(), "WITHDRAWN")) {
            throw new BusinessException(ErrorCode.WITHDRAWN);
        }

        // 정지 회원인지 확인
        if (Objects.equals(entity.get().getStatus(), "SUSPENDED")) {
            throw new BusinessException(ErrorCode.SUSPENDED, toSuspendMessage(entity.get().getSuspendReason()));
        }

        // 정상 회원인지 확인
        if (!Objects.equals(entity.get().getStatus(), "ACTIVE")) {
            throw new BusinessException(ErrorCode.NOT_ACTIVE);
        }
        log.info("[회원검증] 회원 상태 확인 완료");

        return entity.get();
    }

    // 탈퇴한 회원의 원래 이메일·비밀번호로 로그인했는지 확인 (박도영 2026-12-29)
    private void checkWithdrawnUser(AuthLoginRequest reqDto) {
        boolean withdrawn = authRepository
                .findByStatusAndEmailStartingWith("WITHDRAWN", reqDto.getEmail() + "_").stream()
                .anyMatch(user -> passwordEncoder.matches(reqDto.getPassword(), user.getPassword()));
        if (withdrawn) {
            throw new BusinessException(ErrorCode.WITHDRAWN);
        }
    }

    // 정지 회원에게 보여줄 문구 : 관리자가 입력한 정지 사유 포함 (박도영 2026-12-29)
    private String toSuspendMessage(String suspendReason) {
        if (suspendReason == null || suspendReason.isBlank()) {
            return "이용이 정지된 계정입니다. 자세한 사유는 고객센터로 문의해 주세요.";
        }
        return "이용이 정지된 계정입니다. 정지 사유 : " + suspendReason;
    }

    @Override
    public Optional<AuthEntity> findById(Long userId) {
        return authRepository.findById(userId);
    }

    @Override
    public List<Long> findPremiumUserIdList() {
        return authRepository.findPremiumUserIdList();
    }

    @Override
    @Transactional
    public AuthRegisterResponse createUser(AuthRegisterRequest reqDto) {
        // email 중복 여부 확인
        if (authRepository.existsByEmail(reqDto.getEmail())) {
            throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
        }

        // nickname 중복 여부 확인 (작성자 : 박도영, 2026-12-21)
        if (authRepository.existsByNickname(reqDto.getNickname())) {
            throw new BusinessException(ErrorCode.DUPLICATE_NICKNAME);
        }

        // 이메일 인증 완료 여부 확인 (작성자 : 박도영, 2026-12-28)
        emailVerificationService.useVerification(reqDto.getEmail());

        // 비밀번호 해싱 및 Entity변환
        String hashPassword = passwordEncoder.encode(reqDto.getPassword());
        AuthEntity entity = AuthConverter.toEntity(reqDto);
        entity.changePassword(hashPassword);

        authRepository.save(entity);
        log.info("[회원가입 성공] 회원 id : {}, email : {}, nickname : {}, 생성일 : {}",
                entity.getUserId(), entity.getEmail(), entity.getNickname(), entity.getCreatedAt());

        return AuthConverter.toAuthRegisterResponse(entity);

    }

    // 리프레시 토큰 생성
    @Override
    @Transactional
    public String issueRefreshToken(AuthEntity user) {
        String token = jwtUtil.generateRefreshToken(user.getUserId());
        Claims claims = jwtUtil.validateToken(token, "refresh");
        refreshTokenRepository.save(TokenEntity.builder()
                .tokenValue(token)
                .user(user)
                .issuedAt(claims.getIssuedAt())
                .expiresAt(claims.getExpiration())
                .build()
        );
        return token;
    }
}
