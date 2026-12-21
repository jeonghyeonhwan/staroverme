package starsoverme.domain.follow.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.follow.entity.FollowEntity;

import java.util.List;
import java.util.Optional;


public interface FollowRepository extends JpaRepository<FollowEntity,Long> {

    List<FollowEntity> findByFollowingIdOrderByFollowedAtDesc(Long userId);

    boolean existsByFollowingIdAndFollowerId(Long followingId, Long followerId);

}
