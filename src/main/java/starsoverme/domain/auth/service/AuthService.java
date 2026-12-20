package starsoverme.domain.auth.service;

import starsoverme.domain.auth.dto.AuthRegisterRequest;
import starsoverme.domain.auth.dto.AuthRegisterResponse;

public interface AuthService {

    AuthRegisterResponse signup(AuthRegisterRequest reqDto);
}
