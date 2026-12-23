package starsoverme.domain.user.repository;
// 작성자 : 박도영, 작성일 : 2026-12-23

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.post.entity.PostEntity;
import starsoverme.domain.post.entity.PostStatus;
import starsoverme.domain.post.entity.PostVisibility;

import java.time.LocalDateTime;
import java.util.List;

// 마이페이지 전용 쿼리
public interface UserRepository extends JpaRepository<AuthEntity, Long> {

    // 나를 제외하고 같은 닉네임을 쓰는 회원이 있는지 확인
    boolean existsByNicknameAndUserIdNot(String nickname, Long userId);

    // 자동 갱신 중인 구독 수 : 해지하면 만료일 전이라도 세지 않음
    // TODO 구독 엔티티가 생기면 결제 파트의 조회 메서드로 교체
    @Query(value = """
            SELECT COUNT(*) FROM subscription
            WHERE user_id = :userId AND status = 'ACTIVE' AND is_auto_renewal = 1
            """, nativeQuery = true)
    long countRenewingSubscriptions(@Param("userId") Long userId);

    // 탈퇴 회원의 팔로워·팔로잉 관계 모두 삭제
    @Modifying
    @Query("DELETE FROM FollowEntity f WHERE f.fromUserId = :userId OR f.toUserId = :userId")
    void deleteFollows(@Param("userId") Long userId);

    // 활동 개수 : 삭제된 게시글과 거기에 단 댓글·좋아요는 제외
    // 좋아요는 지금 볼 수 있는 글만 셈 (전체 공개 + 내 글 + 내가 팔로우한 회원의 글)
    @Query("""
            SELECT (SELECT COUNT(p) FROM PostEntity p
                    WHERE p.user.userId = u.userId AND p.status = :status) AS postCount,
                   (SELECT COUNT(c) FROM CommentEntity c JOIN PostEntity cp ON cp.postId = c.postId
                    WHERE c.userId = u.userId AND cp.status = :status) AS commentCount,
                   (SELECT COUNT(l) FROM LikeEntity l JOIN l.post lp
                    WHERE l.user.userId = u.userId AND lp.status = :status
                      AND (lp.visibility = :publicVisibility
                           OR lp.user.userId = u.userId
                           OR EXISTS (SELECT f FROM FollowEntity f
                                      WHERE f.toUserId = lp.user.userId
                                        AND f.fromUserId = u.userId))) AS likeCount,
                   (SELECT COUNT(fr) FROM FollowEntity fr WHERE fr.toUserId = u.userId) AS followerCount,
                   (SELECT COUNT(fg) FROM FollowEntity fg WHERE fg.fromUserId = u.userId) AS followingCount
            FROM AuthEntity u
            WHERE u.userId = :userId
            """)
    UserActivityCount countActivity(
            @Param("userId") Long userId,
            @Param("status") PostStatus status,
            @Param("publicVisibility") PostVisibility publicVisibility
    );

    // 내 게시글 목록
    @Query("SELECT p FROM PostEntity p WHERE p.user.userId = :userId AND p.status = :status")
    Slice<PostEntity> findPostList(
            @Param("userId") Long userId,
            @Param("status") PostStatus status,
            Pageable pageable
    );

    // 좋아요한 글 목록 (최근에 누른 순) : 볼 수 있는 글의 조건은 countActivity 의 likeCount 와 같음
    @Query("""
            SELECT p FROM LikeEntity l JOIN l.post p
            WHERE l.user.userId = :userId AND p.status = :status
              AND (p.visibility = :publicVisibility
                   OR p.user.userId = :userId
                   OR EXISTS (SELECT f FROM FollowEntity f
                              WHERE f.toUserId = p.user.userId
                                AND f.fromUserId = :userId))
            ORDER BY l.likedAt DESC, l.likeId DESC
            """)
    Slice<PostEntity> findLikedPostList(
            @Param("userId") Long userId,
            @Param("status") PostStatus status,
            @Param("publicVisibility") PostVisibility publicVisibility,
            Pageable pageable
    );

    // 내 댓글 목록 (최신순) : 삭제된 게시글에 단 댓글은 제외
    @Query("""
            SELECT c.id AS commentId, p.postId AS postId, p.title AS postTitle,
                   c.content AS content, c.createdAt AS createdAt
            FROM CommentEntity c JOIN PostEntity p ON p.postId = c.postId
            WHERE c.userId = :userId AND p.status = :status
            ORDER BY c.createdAt DESC, c.id DESC
            """)
    Slice<UserComment> findCommentList(
            @Param("userId") Long userId,
            @Param("status") PostStatus status,
            Pageable pageable
    );

    // 게시글별 댓글 수 (댓글이 없는 게시글은 결과에 없음)
    @Query("""
            SELECT c.postId AS postId, COUNT(c) AS commentCount
            FROM CommentEntity c
            WHERE c.postId IN :postIdList
            GROUP BY c.postId
            """)
    List<PostCommentCount> countCommentsByPostIds(@Param("postIdList") List<Long> postIdList);

    // countActivity 결과
    interface UserActivityCount {
        Long getPostCount();

        Long getCommentCount();

        Long getLikeCount();

        Long getFollowerCount();

        Long getFollowingCount();
    }

    // findCommentList 결과 1줄
    interface UserComment {
        Long getCommentId();

        Long getPostId();

        String getPostTitle();

        String getContent();

        LocalDateTime getCreatedAt();
    }

    // countCommentsByPostIds 결과 1줄
    interface PostCommentCount {
        Long getPostId();

        Long getCommentCount();
    }
}
