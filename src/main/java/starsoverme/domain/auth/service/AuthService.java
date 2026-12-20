package starsoverme.domain.auth.service;
// 작성자 : 박도영, 작성일 : 2026-12-19, 수정일 : 2026-12-20

import starsoverme.domain.auth.dto.AuthRegisterRequest;
import starsoverme.domain.auth.dto.AuthRegisterResponse;

public interface AuthService {

    AuthRegisterResponse createUser(AuthRegisterRequest reqDto);
}
