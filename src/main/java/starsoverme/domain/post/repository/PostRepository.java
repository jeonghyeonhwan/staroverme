package starsoverme.domain.post.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.post.entity.PostEntity;

public interface PostRepository extends JpaRepository<PostEntity, Long> {
}