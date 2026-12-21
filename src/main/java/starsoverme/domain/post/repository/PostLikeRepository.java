package starsoverme.domain.post.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.post.entity.PostLikeEntity;

import java.util.Optional;

public interface PostLikeRepository extends JpaRepository<PostLikeEntity, Long> {

    // 좋아요 확인
    boolean existsByPost_PostIdAndUser_UserId(Long postId, Long userId);

    // 좋아요 취소
    Optional<PostLikeEntity> findByPost_PostIdAndUser_UserId(Long postId, Long userId);
}