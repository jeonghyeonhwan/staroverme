package starsoverme.domain.auth.service;

import starsoverme.domain.auth.dto.AuthLoginRequest;
import starsoverme.domain.auth.entity.AuthEntity;

public interface AuthService {
    AuthEntity create(AuthEntity authEntity);

    AuthEntity isRegister(AuthLoginRequest Dto);

    String passwordEncode(String rawPassword);
}
