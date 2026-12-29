package starsoverme.domain.user.service;
// 작성자 : 박도영, 작성일 : 2026-12-23

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.repository.RefreshTokenRepository;
import starsoverme.domain.auth.service.EmailVerificationService;
import starsoverme.domain.post.entity.PostEntity;
import starsoverme.domain.post.entity.PostPhotoEntity;
import starsoverme.domain.post.entity.PostStatus;
import starsoverme.domain.post.entity.PostVisibility;
import starsoverme.domain.post.repository.PostPhotoRepository;
import starsoverme.domain.user.converter.UserConverter;
import starsoverme.domain.user.dto.UserAlarmUpdateRequest;
import starsoverme.domain.user.dto.UserCommentListResponse;
import starsoverme.domain.user.dto.UserFollowListResponse;
import starsoverme.domain.user.dto.UserNicknameUpdateRequest;
import starsoverme.domain.user.dto.UserPasswordUpdateRequest;
import starsoverme.domain.user.dto.UserPhotoResponse;
import starsoverme.domain.user.dto.UserPostListResponse;
import starsoverme.domain.user.dto.UserProfileResponse;
import starsoverme.domain.user.dto.UserPublicProfileResponse;
import starsoverme.domain.user.dto.UserWithdrawRequest;
import starsoverme.domain.user.repository.UserRepository;
import starsoverme.domain.user.repository.UserRepository.PostCommentCount;
import starsoverme.domain.user.repository.UserRepository.PublicActivityCount;
import starsoverme.domain.user.repository.UserRepository.UserActivityCount;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// 마이페이지 · 회원 프로필
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private static final int PAGE_SIZE = 12;
    private static final int MAX_PAGE = 1_000_000;    // 너무 큰 페이지 번호는 조회 위치가 int 범위를 넘어 오류가 남

    private final UserRepository userRepository;
    private final PostPhotoRepository postPhotoRepository;
    private final UserPhotoStorage userPhotoStorage;
    private final PasswordEncoder passwordEncoder;
    private final EmailVerificationService emailVerificationService;
    private final RefreshTokenRepository refreshTokenRepository;

    // 비밀번호 변경 인증 코드 발송
    public void sendPasswordCode(Long loginUserId) {
        emailVerificationService.sendPasswordCode(getLoginUser(loginUserId).getEmail());
    }

    // 비밀번호 변경 인증 코드 확인 (실패 횟수가 저장되어야 해서 @Transactional 을 붙이지 않음)
    public void confirmPasswordCode(Long loginUserId, String code) {
        emailVerificationService.confirmCode(getLoginUser(loginUserId).getEmail(), code);
    }

    // 내 정보 조회
    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(Long loginUserId) {
        AuthEntity user = getLoginUser(loginUserId);
        UserActivityCount count =
                userRepository.countActivity(loginUserId, PostStatus.NORMAL, PostVisibility.PUBLIC);
        return UserConverter.toProfileResponse(user, count);
    }

    // 내 게시글 목록 조회 (최신순)
    @Transactional(readOnly = true)
    public UserPostListResponse getPostList(Long loginUserId, int page) {
        requireLogin(loginUserId);
        return getUserPostList(loginUserId, loginUserId, page);
    }

    // 좋아요한 글 목록 조회 (최근에 누른 순)
    @Transactional(readOnly = true)
    public UserPostListResponse getLikedPostList(Long loginUserId, int page) {
        requireLogin(loginUserId);
        return toPostListResponse(userRepository.findLikedPostList(
                loginUserId,
                PostStatus.NORMAL,
                PostVisibility.PUBLIC,
                PageRequest.of(Math.clamp(page, 0, MAX_PAGE), PAGE_SIZE)
        ));
    }

    // 내 댓글 목록 조회 (최신순)
    @Transactional(readOnly = true)
    public UserCommentListResponse getCommentList(Long loginUserId, int page) {
        return getUserCommentList(loginUserId, loginUserId, page);
    }

    // 다른 회원 프로필 조회 (비회원 가능)
    @Transactional(readOnly = true)
    public UserPublicProfileResponse getPublicProfile(Long userId, Long loginUserId) {
        AuthEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_USER));
        PublicActivityCount count = userRepository.countPublicActivity(
                userId, loginUserId, PostStatus.NORMAL, PostVisibility.PUBLIC);
        return UserConverter.toPublicProfileResponse(user, count, loginUserId);
    }

    // 회원의 게시글 목록 조회 (최신순, 비회원 가능) : 팔로우 공개 글은 본인과 팔로워에게만
    @Transactional(readOnly = true)
    public UserPostListResponse getUserPostList(Long userId, Long loginUserId, int page) {
        Pageable pageable = PageRequest.of(
                Math.clamp(page, 0, MAX_PAGE), PAGE_SIZE, Sort.by(Sort.Direction.DESC, "createdAt", "postId"));
        return toPostListResponse(userRepository.findPostList(
                userId, loginUserId, PostStatus.NORMAL, PostVisibility.PUBLIC, pageable));
    }

    // 회원의 댓글 목록 조회 (최신순) : 볼 수 없는 글의 댓글은 제외
    @Transactional(readOnly = true)
    public UserCommentListResponse getUserCommentList(Long userId, Long loginUserId, int page) {
        requireLogin(loginUserId);
        return UserConverter.toCommentListResponse(userRepository.findCommentList(
                userId,
                loginUserId,
                PostStatus.NORMAL,
                PostVisibility.PUBLIC,
                PageRequest.of(Math.clamp(page, 0, MAX_PAGE), PAGE_SIZE)
        ));
    }

    // 팔로워 목록 조회 (최근에 팔로우한 순)
    @Transactional(readOnly = true)
    public UserFollowListResponse getFollowerList(Long userId, Long loginUserId, int page) {
        requireLogin(loginUserId);
        return UserConverter.toFollowListResponse(userRepository.findFollowerList(
                userId,
                loginUserId,
                PostStatus.NORMAL,
                PostVisibility.PUBLIC,
                PageRequest.of(Math.clamp(page, 0, MAX_PAGE), PAGE_SIZE)
        ), loginUserId);
    }

    // 팔로잉 목록 조회 (최근에 팔로우한 순)
    @Transactional(readOnly = true)
    public UserFollowListResponse getFollowingList(Long userId, Long loginUserId, int page) {
        requireLogin(loginUserId);
        return UserConverter.toFollowListResponse(userRepository.findFollowingList(
                userId,
                loginUserId,
                PostStatus.NORMAL,
                PostVisibility.PUBLIC,
                PageRequest.of(Math.clamp(page, 0, MAX_PAGE), PAGE_SIZE)
        ), loginUserId);
    }

    // 프로필 사진 변경 : 새 사진을 저장하고 기존 사진 파일은 삭제
    @Transactional
    public UserPhotoResponse updatePhoto(Long loginUserId, MultipartFile photo) {
        AuthEntity user = getLoginUser(loginUserId);
        String newPhotoUrl = userPhotoStorage.store(photo);
        deletePhotoFile(user);
        user.changeProfileImage(newPhotoUrl);
        log.info("[프로필 사진 변경] 회원 id : {}", loginUserId);
        return UserPhotoResponse.builder()
                .profileImageUrl(newPhotoUrl)
                .build();
    }

    // 닉네임 변경
    @Transactional
    public void updateNickname(Long loginUserId, UserNicknameUpdateRequest request) {
        AuthEntity user = getLoginUser(loginUserId);
        if (userRepository.existsByNicknameAndUserIdNot(request.getNickname(), loginUserId)) {
            throw new BusinessException(ErrorCode.DUPLICATE_NICKNAME);
        }
        user.changeNickname(request.getNickname());
        log.info("[닉네임 변경] 회원 id : {}", loginUserId);
    }

    // 비밀번호 변경 : 현재 비밀번호가 맞을 때만
    @Transactional
    public void updatePassword(Long loginUserId, UserPasswordUpdateRequest request) {
        AuthEntity user = getLoginUser(loginUserId);
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.BAD_PASSWORD);
        }
        emailVerificationService.useVerification(user.getEmail());
        user.changePassword(passwordEncoder.encode(request.getNewPassword()));
        log.info("[비밀번호 변경] 회원 id : {}", loginUserId);
    }

    // 알림 수신 설정 변경
    @Transactional
    public void updateAlarms(Long loginUserId, UserAlarmUpdateRequest request) {
        getLoginUser(loginUserId).changeAlarms(
                request.getActivityAlarm(),
                request.getSubscriptionAlarm(),
                request.getSpotAlarm()
        );
        log.info("[알림 설정 변경] 회원 id : {}", loginUserId);
    }

    // 회원 탈퇴 (논리 삭제) : 회원 정보와 게시글·댓글은 남기고 팔로우 관계만 삭제
    @Transactional
    public void withdraw(Long loginUserId, UserWithdrawRequest request) {
        AuthEntity user = getLoginUser(loginUserId);
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.BAD_PASSWORD);
        }
        if (userRepository.countRenewingSubscriptions(loginUserId) > 0) {
            throw new BusinessException(ErrorCode.ACTIVE_SUBSCRIPTION);
        }
        userRepository.deleteFollows(loginUserId);
        refreshTokenRepository.deleteByUser(user);
        user.withdraw();
        log.info("[회원 탈퇴] 회원 id : {}", loginUserId);
    }

    // 등록된 프로필 사진 파일 삭제 (DB 저장이 끝난 뒤에 지워짐)
    private void deletePhotoFile(AuthEntity user) {
        if (user.getProfileImageUrl() != null) {
            userPhotoStorage.deleteAfterCommit(user.getProfileImageUrl());
        }
    }

    // 게시글들의 대표 사진과 댓글 수를 한 번에 조회해서 합침
    private UserPostListResponse toPostListResponse(Slice<PostEntity> postSlice) {
        List<Long> postIdList = postSlice.getContent().stream()
                .map(PostEntity::getPostId)
                .toList();
        Map<Long, String> thumbnailMap = postPhotoRepository
                .findByPost_PostIdInAndRepresentativeTrue(postIdList).stream()
                .collect(Collectors.toMap(
                        photo -> photo.getPost().getPostId(),
                        PostPhotoEntity::getFilePath,
                        (first, second) -> first
                ));
        Map<Long, Long> commentCountMap = userRepository.countCommentsByPostIds(postIdList).stream()
                .collect(Collectors.toMap(PostCommentCount::getPostId, PostCommentCount::getCommentCount));

        return UserConverter.toPostListResponse(postSlice, thumbnailMap, commentCountMap);
    }

    // 로그인한 회원 조회 : 탈퇴 전에 발급된 토큰이 남아 있으면 거부
    private AuthEntity getLoginUser(Long loginUserId) {
        requireLogin(loginUserId);
        AuthEntity user = userRepository.findById(loginUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_USER));
        if ("WITHDRAWN".equals(user.getStatus())) {
            throw new BusinessException(ErrorCode.WITHDRAWN);
        }
        return user;
    }

    // 로그인하지 않았으면 401 (토큰이 없으면 loginUserId가 null)
    private void requireLogin(Long loginUserId) {
        if (loginUserId == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }
    }
}
