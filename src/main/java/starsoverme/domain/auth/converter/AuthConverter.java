package starsoverme.domain.auth.converter;

import starsoverme.domain.auth.dto.AuthRegisterRequest;
import starsoverme.domain.auth.dto.AuthRegisterResponse;
import starsoverme.domain.auth.entity.AuthEntity;

// AuthEntity -> AuthDto 변환
public final class AuthConverter {
    private AuthConverter() {}

    // [DTO] AuthRegisterRequest -> [Entity] AuthEntity
    public static AuthEntity toEntity(AuthRegisterRequest req) {
        return AuthEntity.builder()
                .email(req.getEmail())
                .password(req.getPassword())
                .nickname(req.getNickname())
                .build();
    }

    public static AuthRegisterResponse toAuthRegisterResp(AuthEntity entity) {
        return AuthRegisterResponse.builder()
                .email(entity.getEmail())
                .nickname(entity.getNickname())
                .userId(entity.getUserId())
                .build();
    }


}
