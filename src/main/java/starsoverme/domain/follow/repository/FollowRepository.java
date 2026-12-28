package starsoverme.domain.follow.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import starsoverme.domain.follow.entity.FollowEntity;

import java.util.List;
import java.util.Optional;


public interface FollowRepository extends JpaRepository<FollowEntity,Long> {

    // 나를 팔로우한 사람들 (팔로워) : 탈퇴한 회원은 제외
    @Query("""
            SELECT f FROM FollowEntity f JOIN AuthEntity u ON u.userId = f.fromUserId
            WHERE f.toUserId = :toUserId AND u.status <> 'WITHDRAWN'
            ORDER BY f.followedAt DESC
            """)
    List<FollowEntity> findFollowerList(Long toUserId);

    boolean existsByFromUserIdAndToUserId(Long fromUserId, Long toUserId);

    Optional<FollowEntity> findByFromUserIdAndToUserId(Long fromUserId, Long toUserId);

}
