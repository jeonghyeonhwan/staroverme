package starsoverme.domain.post.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.post.entity.PostHashtagEntity;

public interface PostHashtagRepository extends JpaRepository<PostHashtagEntity, Long> {
}