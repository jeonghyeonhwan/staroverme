package starsoverme.domain.post.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.post.entity.HashtagEntity;

import java.util.Optional;

public interface HashtagRepository extends JpaRepository<HashtagEntity, Long> {
    // 태그 이름으로 조회
    Optional<HashtagEntity> findByTagName(String tagName);
}