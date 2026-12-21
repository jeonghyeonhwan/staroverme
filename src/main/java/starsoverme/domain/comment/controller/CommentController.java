package starsoverme.domain.comment.controller;

import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.comment.dto.CommentCreateRequest;
import starsoverme.domain.comment.dto.CommentResponse;
import starsoverme.domain.comment.dto.CommentUpdateRequest;
import starsoverme.domain.comment.service.CommentService;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.util.List;

@RestController
@RequestMapping("/api/posts/{postId}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    public ResponseEntity<CommentResponse> createComment(
            @PathVariable Long postId,
            @Parameter(hidden = true) @AuthenticationPrincipal Long userId,
            @Valid @RequestBody CommentCreateRequest request
    ) {
        checkLogin(userId);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(commentService.createComment(postId, userId, request));
    }

    @GetMapping
    public ResponseEntity<List<CommentResponse>> getCommentList(
            @PathVariable Long postId
    ) {
        return ResponseEntity.ok(
                commentService.getCommentList(postId)
        );
    }

    @PatchMapping("/{commentId}")
    public ResponseEntity<CommentResponse> updateComment(
            @PathVariable Long postId,
            @PathVariable Long commentId,
            @Parameter(hidden = true) @AuthenticationPrincipal Long userId,
            @Valid @RequestBody CommentUpdateRequest request
    ) {
        checkLogin(userId);

        return ResponseEntity.ok(
                commentService.updateComment(
                        postId,
                        commentId,
                        userId,
                        request
                )
        );
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable Long postId,
            @PathVariable Long commentId,
            @Parameter(hidden = true) @AuthenticationPrincipal Long userId
    ) {
        checkLogin(userId);

        commentService.deleteComment(postId, commentId, userId);

        return ResponseEntity.noContent().build();
    }

    private void checkLogin(Long userId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }
    }
}
