package starsoverme.domain.user.controller;
// 작성자 : 박도영, 작성일 : 2026-12-23

import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import starsoverme.config.security.JwtUtil;
import starsoverme.domain.user.dto.PasswordEmailConfirmRequest;
import starsoverme.domain.user.dto.UserAlarmUpdateRequest;
import starsoverme.domain.user.dto.UserCommentListResponse;
import starsoverme.domain.user.dto.UserNicknameUpdateRequest;
import starsoverme.domain.user.dto.UserPasswordUpdateRequest;
import starsoverme.domain.user.dto.UserPhotoResponse;
import starsoverme.domain.user.dto.UserPostListResponse;
import starsoverme.domain.user.dto.UserProfileResponse;
import starsoverme.domain.user.dto.UserWithdrawRequest;
import starsoverme.domain.user.service.UserService;

// 마이페이지 API : 모두 로그인한 본인 기준
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users/me")
public class UserApiController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    // 내 정보 조회
    @GetMapping
    public ResponseEntity<UserProfileResponse> getProfile(
            @Parameter(hidden = true)
            @AuthenticationPrincipal Long loginUserId
    ) {
        return ResponseEntity.ok(userService.getProfile(loginUserId));
    }

    // 내 게시글 목록 조회
    @GetMapping("/posts")
    public ResponseEntity<UserPostListResponse> getPostList(
            @Parameter(hidden = true)
            @AuthenticationPrincipal Long loginUserId,
            @RequestParam(defaultValue = "0") int page
    ) {
        return ResponseEntity.ok(userService.getPostList(loginUserId, page));
    }

    // 좋아요한 글 목록 조회
    @GetMapping("/likes")
    public ResponseEntity<UserPostListResponse> getLikedPostList(
            @Parameter(hidden = true)
            @AuthenticationPrincipal Long loginUserId,
            @RequestParam(defaultValue = "0") int page
    ) {
        return ResponseEntity.ok(userService.getLikedPostList(loginUserId, page));
    }

    // 내 댓글 목록 조회
    @GetMapping("/comments")
    public ResponseEntity<UserCommentListResponse> getCommentList(
            @Parameter(hidden = true)
            @AuthenticationPrincipal Long loginUserId,
            @RequestParam(defaultValue = "0") int page
    ) {
        return ResponseEntity.ok(userService.getCommentList(loginUserId, page));
    }

    // 프로필 사진 변경
    @PutMapping(value = "/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserPhotoResponse> updatePhoto(
            @Parameter(hidden = true)
            @AuthenticationPrincipal Long loginUserId,
            @RequestParam(required = false) MultipartFile photo
    ) {
        return ResponseEntity.ok(userService.updatePhoto(loginUserId, photo));
    }

    // 닉네임 변경
    @PatchMapping
    public ResponseEntity<Void> updateNickname(
            @Parameter(hidden = true)
            @AuthenticationPrincipal Long loginUserId,
            @RequestBody @Valid UserNicknameUpdateRequest request
    ) {
        userService.updateNickname(loginUserId, request);
        return ResponseEntity.noContent().build();
    }

    // 비밀번호 변경 인증 코드 발송
    @PostMapping("/password/email-code")
    public ResponseEntity<Void> sendPasswordCode(
            @Parameter(hidden = true)
            @AuthenticationPrincipal Long loginUserId
    ) {
        userService.sendPasswordCode(loginUserId);
        return ResponseEntity.noContent().build();
    }

    // 비밀번호 변경 인증 코드 확인
    @PostMapping("/password/email-code/confirm")
    public ResponseEntity<Void> confirmPasswordCode(
            @Parameter(hidden = true)
            @AuthenticationPrincipal Long loginUserId,
            @RequestBody @Valid PasswordEmailConfirmRequest request
    ) {
        userService.confirmPasswordCode(loginUserId, request.getCode());
        return ResponseEntity.noContent().build();
    }

    // 비밀번호 변경
    @PatchMapping("/password")
    public ResponseEntity<Void> updatePassword(
            @Parameter(hidden = true)
            @AuthenticationPrincipal Long loginUserId,
            @RequestBody @Valid UserPasswordUpdateRequest request
    ) {
        userService.updatePassword(loginUserId, request);
        return ResponseEntity.noContent().build();
    }

    // 알림 수신 설정 변경
    @PatchMapping("/alarms")
    public ResponseEntity<Void> updateAlarms(
            @Parameter(hidden = true)
            @AuthenticationPrincipal Long loginUserId,
            @RequestBody @Valid UserAlarmUpdateRequest request
    ) {
        userService.updateAlarms(loginUserId, request);
        return ResponseEntity.noContent().build();
    }

    // 회원 탈퇴 : 처리 후 accessToken 쿠키 삭제
    @PostMapping("/withdraw")
    public ResponseEntity<Void> withdraw(
            @Parameter(hidden = true)
            @AuthenticationPrincipal Long loginUserId,
            @RequestBody @Valid UserWithdrawRequest request
    ) {
        userService.withdraw(loginUserId, request);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, jwtUtil.deleteAccessTokenCookie().toString())
                .header(HttpHeaders.SET_COOKIE, jwtUtil.deleteRefreshTokenCookie().toString())
                .build();
    }
}
