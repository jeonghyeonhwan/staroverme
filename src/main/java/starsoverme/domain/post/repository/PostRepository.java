package starsoverme.domain.post.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import starsoverme.domain.post.entity.PostEntity;
import starsoverme.domain.post.entity.PostStatus;
import starsoverme.domain.post.entity.PostVisibility;

import java.util.Optional;

public interface PostRepository extends JpaRepository<PostEntity, Long> {

    // 삭제되지 않은 게시글 조회
    Optional<PostEntity> findByPostIdAndStatus(Long postId, PostStatus status);

    // 다른 요청이 동시에 바꾸지 못하게 잠그고 조회
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM PostEntity p WHERE p.postId = :postId")
    Optional<PostEntity> findByIdForUpdate(@Param("postId") Long postId);

    // 조회수 1 증가 (동시에 조회해도 빠지지 않도록 DB에서 계산)
    @Modifying
    @Query("UPDATE PostEntity p SET p.viewCount = p.viewCount + 1 WHERE p.postId = :postId")
    void increaseViewCount(@Param("postId") Long postId);

    // 게시글 목록 검색 (전체 공개 + 내 글 + 내가 팔로우한 회원의 팔로우 공개 글)
    @Query("""
            SELECT p FROM PostEntity p
            JOIN FETCH p.user
            WHERE p.status = :status
              AND (p.visibility = :publicVisibility
                   OR p.user.userId = :loginUserId
                   OR EXISTS (SELECT f FROM FollowEntity f
                              WHERE f.toUserId = p.user.userId
                                AND f.fromUserId = :loginUserId))
              AND (:followOnly = FALSE
                   OR EXISTS (SELECT f FROM FollowEntity f
                              WHERE f.toUserId = p.user.userId
                                AND f.fromUserId = :loginUserId))
              AND (:regionId IS NULL OR p.regionId = :regionId)
              AND (:keyword IS NULL
                   OR p.title LIKE CONCAT('%', :keyword, '%')
                   OR p.shootingLocationAddress LIKE CONCAT('%', :keyword, '%'))
            """)
    Slice<PostEntity> searchPostList(
            @Param("status") PostStatus status,
            @Param("publicVisibility") PostVisibility publicVisibility,
            @Param("loginUserId") Long loginUserId,
            @Param("followOnly") boolean followOnly,
            @Param("regionId") Long regionId,
            @Param("keyword") String keyword,
            Pageable pageable
    );
}