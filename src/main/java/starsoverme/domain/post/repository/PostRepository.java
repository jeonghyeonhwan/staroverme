package starsoverme.domain.post.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.post.entity.PostEntity;
import starsoverme.domain.post.entity.PostStatus;

import java.util.Optional;

public interface PostRepository extends JpaRepository<PostEntity, Long> {

    Optional<PostEntity> findByPostIdAndStatus(Long postId, PostStatus status);
}