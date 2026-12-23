package starsoverme.domain.like.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.like.entity.LikeEntity;

import java.util.Optional;

public interface LikeRepository extends JpaRepository<LikeEntity, Long> {

    // 좋아요 확인
    boolean existsByPost_PostIdAndUser_UserId(Long postId, Long userId);

    // 좋아요 취소
    Optional<LikeEntity> findByPost_PostIdAndUser_UserId(Long postId, Long userId);
}