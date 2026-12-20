package starsoverme.domain.auth.service;

import starsoverme.domain.auth.entity.AuthEntity;

public interface AuthService {
    AuthEntity create(AuthEntity authEntity);

    String passwordEncode(String rawPassword);
}
