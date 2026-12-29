package starsoverme.domain.like.service;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import starsoverme.common.event.NotificationCreatedEvent;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.like.converter.LikeConverter;
import starsoverme.domain.like.dto.LikeResponse;
import starsoverme.domain.like.entity.LikeEntity;
import starsoverme.domain.like.repository.LikeRepository;
import starsoverme.domain.notification.type.NotificationType;
import starsoverme.domain.post.entity.PostEntity;
import starsoverme.domain.post.service.PostService;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

@Service
@RequiredArgsConstructor
public class LikeService {
    private final LikeRepository likeRepository;
    private final AuthRepository authRepository;
    private final PostService postService;
    private final ApplicationEventPublisher publisher;

    // 좋아요 등록
    @Transactional
    public LikeResponse likePost(Long postId, Long loginUserId) {
        // 1. 로그인 확인 + 볼 수 있는 게시글 조회
        postService.requireLogin(loginUserId);
        postService.lockPost(postId);
        PostEntity post = postService.getViewablePost(postId, loginUserId);

        // 2. 이미 눌렀으면 거절 (같은 회원·게시글 중복 방지)
        if (likeRepository.existsByPost_PostIdAndUser_UserId(postId, loginUserId)) {
            throw new BusinessException(ErrorCode.DUPLICATE_LIKE);
        }

        // 3. 좋아요 저장 + 게시글 좋아요 수 증가
        AuthEntity user = authRepository.getReferenceById(loginUserId);
        likeRepository.save(LikeEntity.builder()
                .post(post)
                .user(user)
                .build());
        post.increaseLikeCount();

        NotificationCreatedEvent event = NotificationCreatedEvent.builder()
                .receiverId(post.getUser().getUserId())
                .senderId(loginUserId)
                .targetId(postId)
                .type(NotificationType.LIKE)
                .build();

        publisher.publishEvent(event);

        return LikeConverter.toLikeResponse(post, true);
    }

    // 좋아요 취소
    @Transactional
    public LikeResponse unlikePost(Long postId, Long loginUserId) {
        // 1. 로그인 확인 + 삭제되지 않은 게시글 조회
        postService.requireLogin(loginUserId);
        postService.lockPost(postId);
        PostEntity post = postService.getNormalPost(postId);

        // 2. 누른 적 없으면 거절
        LikeEntity like = likeRepository.findByPost_PostIdAndUser_UserId(postId, loginUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_LIKE));

        // 3. 좋아요 삭제 + 게시글 좋아요 수 감소
        likeRepository.delete(like);
        post.decreaseLikeCount();

        return LikeConverter.toLikeResponse(post, false);
    }
}