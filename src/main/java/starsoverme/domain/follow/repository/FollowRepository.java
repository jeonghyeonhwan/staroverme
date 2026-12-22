package starsoverme.domain.follow.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.follow.entity.FollowEntity;

import java.util.List;
import java.util.Optional;


public interface FollowRepository extends JpaRepository<FollowEntity,Long> {

    // 나를 팔로우한 사람들 (팔로워)
    List<FollowEntity> findByToUserIdOrderByFollowedAtDesc(Long toUserId);

    boolean existsByFromUserIdAndToUserId(Long fromUserId, Long toUserId);

    Optional<FollowEntity> findByFromUserIdAndToUserId(Long fromUserId, Long toUserId);

}
