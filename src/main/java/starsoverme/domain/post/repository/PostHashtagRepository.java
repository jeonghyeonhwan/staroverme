package starsoverme.domain.post.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.post.entity.PostHashtagEntity;

import java.util.List;

public interface PostHashtagRepository extends JpaRepository<PostHashtagEntity, Long> {

    List<PostHashtagEntity> findByPost_PostId(Long postId);
}