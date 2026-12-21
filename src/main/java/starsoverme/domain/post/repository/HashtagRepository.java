package starsoverme.domain.post.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.post.entity.HashtagEntity;

public interface HashtagRepository extends JpaRepository<HashtagEntity, Long> {
}