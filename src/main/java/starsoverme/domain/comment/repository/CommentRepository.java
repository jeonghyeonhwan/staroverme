package starsoverme.domain.comment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.comment.entity.CommentEntity;

import java.util.List;

public interface CommentRepository extends JpaRepository<CommentEntity, Long> {

    List<CommentEntity> findAllByPostIdOrderByCreatedAtDesc(Long postId);
}
