package starsoverme.domain.auth.repository;
// 작성자 : 박도영, 작성일 : 2026-12-19, 수정일 : 2026-12-20

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import starsoverme.domain.auth.entity.AuthEntity;

import java.util.List;
import java.util.Optional;

public interface AuthRepository extends JpaRepository<AuthEntity, Long> {
    boolean existsByEmail(String email);

    boolean existsByNickname(String nickname);

    Optional<AuthEntity> findByEmail(String email);

    // 탈퇴하면 이메일 뒤에 "_해시"가 붙으므로 앞부분으로 조회 (박도영 2026-12-29)
    List<AuthEntity> findByStatusAndEmailStartingWith(String status, String emailPrefix);

    // 유료 기능을 쓸 수 있는 회원 ID 조회 (정지·탈퇴 회원 제외)
    @Query("""
            SELECT u.userId FROM AuthEntity u
            WHERE u.status = 'ACTIVE'
              AND u.role IN ('PREMIUM', 'ADMIN')
            """)
    List<Long> findPremiumUserIdList();

    // 관리자 회원 목록 조회. 조건이 null 이면 해당 조건은 무시. keyword 는 nickname 또는 email
    @Query("""
            SELECT u FROM AuthEntity u
            WHERE (:keyword IS NULL OR u.nickname LIKE CONCAT('%', :keyword, '%')
                                    OR u.email LIKE CONCAT('%', :keyword, '%'))
              AND (:role IS NULL OR u.role = :role)
              AND (:status IS NULL OR u.status = :status)
            """)
    Page<AuthEntity> searchUsers(@Param("keyword") String keyword,
                                 @Param("role") String role,
                                 @Param("status") String status,
                                 Pageable pageable);
}
