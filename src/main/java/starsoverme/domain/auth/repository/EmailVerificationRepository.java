package starsoverme.domain.auth.repository;
// 작성자 : 박도영, 작성일 : 2026-12-28

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.auth.entity.EmailVerificationEntity;

import java.util.Optional;

public interface EmailVerificationRepository extends JpaRepository<EmailVerificationEntity, Long> {
    Optional<EmailVerificationEntity> findByEmail(String email);
}
