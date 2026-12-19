package starsoverme.domain.auth.converter;

import starsoverme.domain.auth.dto.AuthLoginResponse;
import starsoverme.domain.auth.dto.AuthRegisterRequest;
import starsoverme.domain.auth.entity.AuthEntity;

// AuthEntity -> AuthDto 변환
public final class AuthConverter {
    private AuthConverter() {}

    public static AuthEntity toEntity(AuthRegisterRequest req) {
        return AuthEntity.builder()
                .email(req.getEmail())
                .password(req.getPassword())
                .nickname(req.getNickname())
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
