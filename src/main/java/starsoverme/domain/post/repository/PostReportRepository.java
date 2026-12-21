package starsoverme.domain.post.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.post.entity.PostReportEntity;

public interface PostReportRepository extends JpaRepository<PostReportEntity, Long> {
}