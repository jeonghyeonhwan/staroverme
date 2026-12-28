package starsoverme.domain.auth.service;
// 작성자 : 박도영, 작성일 : 2026-12-19, 수정일 : 2026-12-20

import jakarta.validation.Valid;
import starsoverme.domain.auth.dto.AuthLoginRequest;
import starsoverme.domain.auth.dto.AuthRegisterRequest;
import starsoverme.domain.auth.dto.AuthRegisterResponse;
import starsoverme.domain.auth.entity.AuthEntity;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface AuthService {

    AuthRegisterResponse createUser(AuthRegisterRequest reqDto);

    AuthEntity validateUser(@Valid AuthLoginRequest reqDto);

    String getNickname(Long userId);

    Map<Long, String> getNicknameMap(List<Long> userIdList);

    Optional<AuthEntity> findById(Long userId);

    List<Long> findPremiumUserIdList();

    String getEmail(Long userId);

    String issueRefreshToken(AuthEntity user);

    void deleteRefreshToken(String refreshToken);
}
