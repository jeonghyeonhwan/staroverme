package starsoverme.domain.post.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.post.entity.PostPhotoEntity;

import java.util.List;

public interface PostPhotoRepository extends JpaRepository<PostPhotoEntity, Long> {

    List<PostPhotoEntity> findByPost_PostIdOrderByPhotoIdAsc(Long postId);
}