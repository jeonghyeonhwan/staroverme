package starsoverme.domain.user.controller;
// 작성자 : 박도영, 작성일 : 2026-12-23

import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.user.dto.UserCommentListResponse;
import starsoverme.domain.user.dto.UserFollowListResponse;
import starsoverme.domain.user.dto.UserPostListResponse;
import starsoverme.domain.user.dto.UserPublicProfileResponse;
import starsoverme.domain.user.service.UserService;

// 다른 회원 프로필 API : 프로필·게시글은 비회원도 조회 가능, 나머지는 로그인 필요
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users/{userId:\\d+}")
public class UserProfileApiController {

    private final UserService userService;

    // 회원 프로필 조회
    @GetMapping
    public ResponseEntity<UserPublicProfileResponse> getPublicProfile(
            @PathVariable Long userId,
            @Parameter(hidden = true)
            @AuthenticationPrincipal Long loginUserId
    ) {
        return ResponseEntity.ok(userService.getPublicProfile(userId, loginUserId));
    }

    // 회원 게시글 목록 조회
    @GetMapping("/posts")
    public ResponseEntity<UserPostListResponse> getUserPostList(
            @PathVariable Long userId,
            @Parameter(hidden = true)
            @AuthenticationPrincipal Long loginUserId,
            @RequestParam(defaultValue = "0") int page
    ) {
        return ResponseEntity.ok(userService.getUserPostList(userId, loginUserId, page));
    }

    // 회원 댓글 목록 조회
    @GetMapping("/comments")
    public ResponseEntity<UserCommentListResponse> getUserCommentList(
            @PathVariable Long userId,
            @Parameter(hidden = true)
            @AuthenticationPrincipal Long loginUserId,
            @RequestParam(defaultValue = "0") int page
    ) {
        return ResponseEntity.ok(userService.getUserCommentList(userId, loginUserId, page));
    }

    // 팔로워 목록 조회
    @GetMapping("/followers")
    public ResponseEntity<UserFollowListResponse> getFollowerList(
            @PathVariable Long userId,
            @Parameter(hidden = true)
            @AuthenticationPrincipal Long loginUserId,
            @RequestParam(defaultValue = "0") int page
    ) {
        return ResponseEntity.ok(userService.getFollowerList(userId, loginUserId, page));
    }

    // 팔로잉 목록 조회
    @GetMapping("/followings")
    public ResponseEntity<UserFollowListResponse> getFollowingList(
            @PathVariable Long userId,
            @Parameter(hidden = true)
            @AuthenticationPrincipal Long loginUserId,
            @RequestParam(defaultValue = "0") int page
    ) {
        return ResponseEntity.ok(userService.getFollowingList(userId, loginUserId, page));
    }
}
