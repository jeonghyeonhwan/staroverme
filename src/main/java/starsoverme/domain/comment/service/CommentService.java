package starsoverme.domain.comment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import starsoverme.common.event.NotificationCreatedEvent;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.comment.converter.CommentConverter;
import starsoverme.domain.comment.dto.CommentCreateRequest;
import starsoverme.domain.comment.dto.CommentResponse;
import starsoverme.domain.comment.dto.CommentUpdateRequest;
import starsoverme.domain.comment.entity.CommentEntity;
import starsoverme.domain.comment.repository.CommentRepository;
import starsoverme.domain.notification.type.NotificationType;
import starsoverme.domain.post.entity.PostEntity;
import starsoverme.domain.post.entity.PostStatus;
import starsoverme.domain.post.repository.PostRepository;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final AuthRepository authRepository;
    private final CommentConverter commentConverter;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Transactional
    public CommentResponse createComment(
            Long postId,
            Long userId,
            CommentCreateRequest request
    ) {
        requireLogin(userId);

        PostEntity post = postRepository
                .findByPostIdAndStatus(postId, PostStatus.NORMAL)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_POST));

        CommentEntity comment = commentRepository.save(
                CommentEntity.builder()
                        .postId(postId)
                        .userId(userId)
                        .content(request.content())
                        .createdAt(LocalDateTime.now())
                        .build()
        );

        applicationEventPublisher.publishEvent(
                new NotificationCreatedEvent(
                        post.getUser().getUserId(),
                        userId,
                        postId,
                        NotificationType.COMMENT
                )
        );

        return commentConverter.toCommentResponse(
                comment,
                getNickname(userId),
                true,
                true
        );
    }

    private void requireLogin(Long userId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }
    }

    private String getNickname(Long userId) {
        return authRepository.findById(userId)
                .map(AuthEntity::getDisplayNickname)
                .orElse("알수없음");
    }

    public List<CommentResponse> getCommentList(Long postId, Long userId) {
        PostEntity post = postRepository.findByPostIdAndStatus(postId, PostStatus.NORMAL)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_POST));

        List<CommentResponse> commentResponseList = new ArrayList<>();

        for (CommentEntity comment :
                commentRepository.findAllByPostIdOrderByCreatedAtDesc(postId)) {
            boolean mine = comment.getUserId().equals(userId);
            commentResponseList.add(
                    commentConverter.toCommentResponse(
                            comment,
                            getNickname(comment.getUserId()),
                            mine,
                            mine || post.isOwner(userId)
                    )
            );
        }
        return commentResponseList;
    }

    @Transactional
    public CommentResponse updateComment(
            Long postId,
            Long commentId,
            Long userId,
            CommentUpdateRequest request
    ) {
        requireLogin(userId);

        CommentEntity comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_COMMENT));

        if (!comment.getPostId().equals(postId)) {
            throw new BusinessException(ErrorCode.NOT_FOUND_COMMENT);
        }

        if (!comment.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN_COMMENT);
        }

        comment.updateContent(request.content());

        return commentConverter.toCommentResponse(
                comment,
                getNickname(userId),
                true,
                true
        );
    }

    @Transactional
    public void deleteComment(
            Long postId,
            Long commentId,
            Long userId
    ) {
        requireLogin(userId);

        PostEntity post = postRepository
                .findByPostIdAndStatus(postId, PostStatus.NORMAL)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_POST));

        CommentEntity comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_COMMENT));

        if (!comment.getPostId().equals(postId)) {
            throw new BusinessException(ErrorCode.NOT_FOUND_COMMENT);
        }

        boolean commentOwner = comment.getUserId().equals(userId);
        boolean postOwner = post.isOwner(userId);

        if (!commentOwner && !postOwner) {
            throw new BusinessException(ErrorCode.FORBIDDEN_COMMENT);
        }

        commentRepository.delete(comment);
    }
}