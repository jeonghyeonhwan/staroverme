package starsoverme.domain.auth.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.auth.entity.AuthEntity;

import java.util.Optional;

public interface AuthRepository extends JpaRepository<AuthEntity, Integer> {

    Optional<AuthEntity> findByEmail(String email);
}
