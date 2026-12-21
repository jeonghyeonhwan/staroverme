package starsoverme.domain.auth.service;
// 작성자 : 박도영, 작성일 : 2026-12-19, 수정일 : 2026-12-20

import jakarta.validation.Valid;
import starsoverme.domain.auth.dto.AuthLoginRequest;
import starsoverme.domain.auth.dto.AuthRegisterRequest;
import starsoverme.domain.auth.dto.AuthRegisterResponse;
import starsoverme.domain.auth.entity.AuthEntity;

public interface AuthService {

    AuthRegisterResponse createUser(AuthRegisterRequest reqDto);

    AuthEntity validateUser(@Valid AuthLoginRequest reqDto);
}
