package starsoverme.domain.auth.repository;
// 작성자 : 박도영, 작성일 : 2026-12-19, 수정일 : 2026-12-20

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.auth.entity.AuthEntity;
import java.util.Optional;

public interface AuthRepository extends JpaRepository<AuthEntity, Long> {


public interface AuthRepository1 extends JpaRepository<AuthEntity, Integer> {

    boolean existsByEmail(String email);
    Optional<AuthEntity> findByEmail(String email);
}
