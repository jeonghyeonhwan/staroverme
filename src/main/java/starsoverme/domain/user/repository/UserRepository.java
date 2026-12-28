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

// 마이페이지 · 회원 프로필 전용 쿼리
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
                   (SELECT COUNT(fr) FROM FollowEntity fr JOIN AuthEntity fu ON fu.userId = fr.fromUserId
                    WHERE fr.toUserId = u.userId AND fu.status <> 'WITHDRAWN') AS followerCount,
                   (SELECT COUNT(fg) FROM FollowEntity fg JOIN AuthEntity gu ON gu.userId = fg.toUserId
                    WHERE fg.fromUserId = u.userId AND gu.status <> 'WITHDRAWN') AS followingCount
            FROM AuthEntity u
            WHERE u.userId = :userId
            """)
    UserActivityCount countActivity(
            @Param("userId") Long userId,
            @Param("status") PostStatus status,
            @Param("publicVisibility") PostVisibility publicVisibility
    );

    // 프로필 활동 개수 : 로그인 회원이 볼 수 있는 글과 댓글만 셈 (비회원이면 loginUserId 가 null → 전체 공개만)
    @Query("""
            SELECT (SELECT COUNT(p) FROM PostEntity p
                    WHERE p.user.userId = u.userId AND p.status = :status
                      AND (p.visibility = :publicVisibility
                           OR p.user.userId = :loginUserId
                           OR EXISTS (SELECT vf FROM FollowEntity vf
                                      WHERE vf.toUserId = p.user.userId
                                        AND vf.fromUserId = :loginUserId))) AS postCount,
                   (SELECT COUNT(c) FROM CommentEntity c JOIN PostEntity cp ON cp.postId = c.postId
                    WHERE c.userId = u.userId AND cp.status = :status
                      AND (cp.visibility = :publicVisibility
                           OR cp.user.userId = :loginUserId
                           OR EXISTS (SELECT vf FROM FollowEntity vf
                                      WHERE vf.toUserId = cp.user.userId
                                        AND vf.fromUserId = :loginUserId)
                           OR c.userId = :loginUserId)) AS commentCount,
                   (SELECT COUNT(fr) FROM FollowEntity fr JOIN AuthEntity fu ON fu.userId = fr.fromUserId
                    WHERE fr.toUserId = u.userId AND fu.status <> 'WITHDRAWN') AS followerCount,
                   (SELECT COUNT(fg) FROM FollowEntity fg JOIN AuthEntity gu ON gu.userId = fg.toUserId
                    WHERE fg.fromUserId = u.userId AND gu.status <> 'WITHDRAWN') AS followingCount,
                   (SELECT COUNT(m) FROM FollowEntity m
                    WHERE m.toUserId = u.userId AND m.fromUserId = :loginUserId) AS myFollowCount
            FROM AuthEntity u
            WHERE u.userId = :userId
            """)
    PublicActivityCount countPublicActivity(
            @Param("userId") Long userId,
            @Param("loginUserId") Long loginUserId,
            @Param("status") PostStatus status,
            @Param("publicVisibility") PostVisibility publicVisibility
    );

    // 회원의 게시글 목록 : 로그인 회원이 볼 수 있는 글만 (본인이면 전부)
    @Query("""
            SELECT p FROM PostEntity p
            WHERE p.user.userId = :userId AND p.status = :status
              AND (p.visibility = :publicVisibility
                   OR p.user.userId = :loginUserId
                   OR EXISTS (SELECT vf FROM FollowEntity vf
                              WHERE vf.toUserId = p.user.userId
                                AND vf.fromUserId = :loginUserId))
            """)
    Slice<PostEntity> findPostList(
            @Param("userId") Long userId,
            @Param("loginUserId") Long loginUserId,
            @Param("status") PostStatus status,
            @Param("publicVisibility") PostVisibility publicVisibility,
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

    // 회원의 댓글 목록 (최신순) : 삭제된 글과 로그인 회원이 볼 수 없는 글의 댓글은 제외 (본인 댓글은 항상 포함)
    @Query("""
            SELECT c.id AS commentId, p.postId AS postId, p.title AS postTitle,
                   c.content AS content, c.createdAt AS createdAt
            FROM CommentEntity c JOIN PostEntity p ON p.postId = c.postId
            WHERE c.userId = :userId AND p.status = :status
              AND (p.visibility = :publicVisibility
                   OR p.user.userId = :loginUserId
                   OR EXISTS (SELECT vf FROM FollowEntity vf
                              WHERE vf.toUserId = p.user.userId
                                AND vf.fromUserId = :loginUserId)
                   OR c.userId = :loginUserId)
            ORDER BY c.createdAt DESC, c.id DESC
            """)
    Slice<UserComment> findCommentList(
            @Param("userId") Long userId,
            @Param("loginUserId") Long loginUserId,
            @Param("status") PostStatus status,
            @Param("publicVisibility") PostVisibility publicVisibility,
            Pageable pageable
    );

    // 팔로워 목록 (최근에 팔로우한 순, 탈퇴한 회원 제외) : 게시글 수는 로그인 회원이 볼 수 있는 글만 셈
    @Query("""
            SELECT u.userId AS userId, u.nickname AS nickname, u.profileImageUrl AS profileImageUrl,
                   u.status AS status,
                   (SELECT COUNT(p) FROM PostEntity p
                    WHERE p.user.userId = u.userId AND p.status = :status
                      AND (p.visibility = :publicVisibility
                           OR p.user.userId = :loginUserId
                           OR EXISTS (SELECT vf FROM FollowEntity vf
                                      WHERE vf.toUserId = p.user.userId
                                        AND vf.fromUserId = :loginUserId))) AS postCount,
                   (SELECT COUNT(m) FROM FollowEntity m
                    WHERE m.toUserId = u.userId AND m.fromUserId = :loginUserId) AS myFollowCount
            FROM FollowEntity f JOIN AuthEntity u ON u.userId = f.fromUserId
            WHERE f.toUserId = :userId AND u.status <> 'WITHDRAWN'
            ORDER BY f.followedAt DESC, f.followId DESC
            """)
    Slice<FollowUser> findFollowerList(
            @Param("userId") Long userId,
            @Param("loginUserId") Long loginUserId,
            @Param("status") PostStatus status,
            @Param("publicVisibility") PostVisibility publicVisibility,
            Pageable pageable
    );

    // 팔로잉 목록 (최근에 팔로우한 순, 탈퇴한 회원 제외) : 게시글 수는 로그인 회원이 볼 수 있는 글만 셈
    @Query("""
            SELECT u.userId AS userId, u.nickname AS nickname, u.profileImageUrl AS profileImageUrl,
                   u.status AS status,
                   (SELECT COUNT(p) FROM PostEntity p
                    WHERE p.user.userId = u.userId AND p.status = :status
                      AND (p.visibility = :publicVisibility
                           OR p.user.userId = :loginUserId
                           OR EXISTS (SELECT vf FROM FollowEntity vf
                                      WHERE vf.toUserId = p.user.userId
                                        AND vf.fromUserId = :loginUserId))) AS postCount,
                   (SELECT COUNT(m) FROM FollowEntity m
                    WHERE m.toUserId = u.userId AND m.fromUserId = :loginUserId) AS myFollowCount
            FROM FollowEntity f JOIN AuthEntity u ON u.userId = f.toUserId
            WHERE f.fromUserId = :userId AND u.status <> 'WITHDRAWN'
            ORDER BY f.followedAt DESC, f.followId DESC
            """)
    Slice<FollowUser> findFollowingList(
            @Param("userId") Long userId,
            @Param("loginUserId") Long loginUserId,
            @Param("status") PostStatus status,
            @Param("publicVisibility") PostVisibility publicVisibility,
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

    // countPublicActivity 결과 (myFollowCount : 로그인 회원이 팔로우 중이면 1)
    interface PublicActivityCount {
        Long getPostCount();

        Long getCommentCount();

        Long getFollowerCount();

        Long getFollowingCount();

        Long getMyFollowCount();
    }

    // findFollowerList · findFollowingList 결과 1줄
    interface FollowUser {
        Long getUserId();

        String getNickname();

        String getProfileImageUrl();

        String getStatus();

        Long getPostCount();

        Long getMyFollowCount();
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
