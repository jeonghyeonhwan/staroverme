package starsoverme.domain.auth.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.repository.AuthRepository;

@Service
public class AuthServiceImpl implements AuthService {

    AuthRepository authRepository;

    @Autowired
    public AuthServiceImpl(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    @Override
    public AuthEntity create(AuthEntity authEntity) {
        return authRepository.save(authEntity);
    }

    @Override
    public void findByEmail(String email) {
        authRepository.findByEmail(email);
    }
}
