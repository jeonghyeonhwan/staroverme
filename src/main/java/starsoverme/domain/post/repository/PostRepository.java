package starsoverme.domain.post.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import starsoverme.domain.post.entity.PostEntity;
import starsoverme.domain.post.entity.PostStatus;
import starsoverme.domain.post.entity.PostVisibility;

import java.util.Optional;

public interface PostRepository extends JpaRepository<PostEntity, Long> {

    // 삭제되지 않은 게시글 조회
    Optional<PostEntity> findByPostIdAndStatus(Long postId, PostStatus status);

    // 게시글 목록 검색
    @Query("""
            SELECT p FROM PostEntity p
            JOIN FETCH p.user
            WHERE p.status = :status
              AND p.visibility = :visibility
              AND (:regionId IS NULL OR p.regionId = :regionId)
              AND (:keyword IS NULL
                   OR p.title LIKE CONCAT('%', :keyword, '%')
                   OR p.shootingLocationAddress LIKE CONCAT('%', :keyword, '%'))
            """)
    Slice<PostEntity> searchPostList(
            @Param("status") PostStatus status,
            @Param("visibility") PostVisibility visibility,
            @Param("regionId") Long regionId,
            @Param("keyword") String keyword,
            Pageable pageable
    );
}