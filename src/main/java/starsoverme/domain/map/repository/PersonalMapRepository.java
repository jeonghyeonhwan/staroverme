// 지도 기능 주석 작성자 : 정몽현, 작성일 : 2026-12-24
package starsoverme.domain.map.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.map.entity.PersonalMapEntity;

import java.util.Optional;

public interface PersonalMapRepository extends JpaRepository<PersonalMapEntity, Long> {
    Optional<PersonalMapEntity> findFirstByUserIdOrderByMapIdDesc(Long userId);

    // 같은 회원이 동시에 저장해도 공개 설정 중복 생성 방지
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM AuthEntity u WHERE u.userId = :userId")
    Optional<AuthEntity> lockOwner(@Param("userId") Long userId);
}
