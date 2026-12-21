package starsoverme.domain.post.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.post.entity.PostPhotoEntity;

public interface PostPhotoRepository extends JpaRepository<PostPhotoEntity, Long> {
}