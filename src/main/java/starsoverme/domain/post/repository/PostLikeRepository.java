package starsoverme.domain.post.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.post.entity.PostLikeEntity;

public interface PostLikeRepository extends JpaRepository<PostLikeEntity, Long> {
}