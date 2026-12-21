package starsoverme.domain.auth.converter;
// 작성자 : 박도영, 작성일 : 2026-12-19, 수정일 : 2026-12-20

import starsoverme.domain.auth.dto.AuthLoginResponse;
import starsoverme.domain.auth.dto.AuthRegisterRequest;
import starsoverme.domain.auth.dto.AuthRegisterResponse;
import starsoverme.domain.auth.entity.AuthEntity;

// AuthEntity <-> Auth...Dto 변환
public final class AuthConverter {
    private AuthConverter() {
    }

    public static AuthEntity toEntity(AuthRegisterRequest req) {
        return AuthEntity.builder()
                .email(req.getEmail())
                .password(req.getPassword())
                .nickname(req.getNickname())
                .build();
    }

    public static AuthRegisterResponse toAuthRegisterResponse(AuthEntity entity) {
        return AuthRegisterResponse.builder()
                .email(entity.getEmail())
                .nickname(entity.getNickname())
                .userId(entity.getUserId())
                .build();
    }

    public static AuthLoginResponse toLoginRespDto(AuthEntity entity, String accessToken) {
        return AuthLoginResponse.builder()
                .email(entity.getEmail())
                .nickname(entity.getNickname())
                .role(entity.getRole())
                .status(entity.getStatus())
                .suspendReason(entity.getSuspendReason())
                .accessToken(accessToken)
                .build();
    }


}
