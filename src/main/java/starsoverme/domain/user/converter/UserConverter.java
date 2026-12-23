package starsoverme.domain.user.converter;
// 작성자 : 박도영, 작성일 : 2026-12-23

import org.springframework.data.domain.Slice;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.post.entity.PostEntity;
import starsoverme.domain.user.dto.UserCommentListResponse;
import starsoverme.domain.user.dto.UserCommentSummaryResponse;
import starsoverme.domain.user.dto.UserFollowListResponse;
import starsoverme.domain.user.dto.UserFollowSummaryResponse;
import starsoverme.domain.user.dto.UserPostListResponse;
import starsoverme.domain.user.dto.UserPostSummaryResponse;
import starsoverme.domain.user.dto.UserProfileResponse;
import starsoverme.domain.user.dto.UserPublicProfileResponse;
import starsoverme.domain.user.repository.UserRepository.FollowUser;
import starsoverme.domain.user.repository.UserRepository.PublicActivityCount;
import starsoverme.domain.user.repository.UserRepository.UserActivityCount;
import starsoverme.domain.user.repository.UserRepository.UserComment;

import java.util.List;
import java.util.Map;

public final class UserConverter {
    private UserConverter() {
    }

    // [Entity] 회원 + 활동 개수 -> DTO
    public static UserProfileResponse toProfileResponse(AuthEntity user, UserActivityCount count) {
        return UserProfileResponse.builder()
                .nickname(user.getNickname())
                .role(user.getRole())
                .profileImageUrl(user.getProfileImageUrl())
                .activityAlarm(user.isActivityAlarm())
                .subscriptionAlarm(user.isSubscriptionAlarm())
                .spotAlarm(user.isSpotAlarm())
                .postCount(count.getPostCount())
                .commentCount(count.getCommentCount())
                .likeCount(count.getLikeCount())
                .followerCount(count.getFollowerCount())
                .followingCount(count.getFollowingCount())
                .build();
    }

    // [Entity] 다른 회원 + 활동 개수 -> DTO
    public static UserPublicProfileResponse toPublicProfileResponse(
            AuthEntity user,
            PublicActivityCount count,
            Long loginUserId
    ) {
        return UserPublicProfileResponse.builder()
                .nickname(user.getNickname())
                .profileImageUrl(user.getProfileImageUrl())
                .postCount(count.getPostCount())
                .commentCount(count.getCommentCount())
                .followerCount(count.getFollowerCount())
                .followingCount(count.getFollowingCount())
                .mine(user.getUserId().equals(loginUserId))
                .following(count.getMyFollowCount() > 0)
                .withdrawn("WITHDRAWN".equals(user.getStatus()))
                .build();
    }

    // 팔로워 · 팔로잉 목록(Slice) -> DTO
    public static UserFollowListResponse toFollowListResponse(Slice<FollowUser> userSlice, Long loginUserId) {
        List<UserFollowSummaryResponse> userList = userSlice.getContent().stream()
                .map(user -> UserFollowSummaryResponse.builder()
                        .userId(user.getUserId())
                        .nickname(user.getNickname())
                        .profileImageUrl(user.getProfileImageUrl())
                        .postCount(user.getPostCount())
                        .mine(user.getUserId().equals(loginUserId))
                        .following(user.getMyFollowCount() > 0)
                        .withdrawn("WITHDRAWN".equals(user.getStatus()))
                        .build())
                .toList();

        return UserFollowListResponse.builder()
                .userList(userList)
                .page(userSlice.getNumber())
                .hasNext(userSlice.hasNext())
                .build();
    }

    // [Entity] 게시글 목록(Slice) + 썸네일 맵 + 댓글 수 맵 -> DTO
    public static UserPostListResponse toPostListResponse(
            Slice<PostEntity> postSlice,
            Map<Long, String> thumbnailMap,
            Map<Long, Long> commentCountMap
    ) {
        List<UserPostSummaryResponse> postList = postSlice.getContent().stream()
                .map(post -> UserPostSummaryResponse.builder()
                        .postId(post.getPostId())
                        .title(post.getTitle())
                        .thumbnailUrl(thumbnailMap.get(post.getPostId()))
                        .shootingLocationAddress(post.getShootingLocationAddress())
                        .shootingDate(post.getShootingDate())
                        .likeCount(post.getLikeCount())
                        .commentCount(commentCountMap.getOrDefault(post.getPostId(), 0L))
                        .build())
                .toList();

        return UserPostListResponse.builder()
                .postList(postList)
                .page(postSlice.getNumber())
                .hasNext(postSlice.hasNext())
                .build();
    }

    // 댓글 목록(Slice) -> DTO
    public static UserCommentListResponse toCommentListResponse(Slice<UserComment> commentSlice) {
        List<UserCommentSummaryResponse> commentList = commentSlice.getContent().stream()
                .map(comment -> UserCommentSummaryResponse.builder()
                        .commentId(comment.getCommentId())
                        .postId(comment.getPostId())
                        .postTitle(comment.getPostTitle())
                        .content(comment.getContent())
                        .createdAt(comment.getCreatedAt())
                        .build())
                .toList();

        return UserCommentListResponse.builder()
                .commentList(commentList)
                .page(commentSlice.getNumber())
                .hasNext(commentSlice.hasNext())
                .build();
    }
}
