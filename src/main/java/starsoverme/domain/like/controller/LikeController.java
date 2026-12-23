package starsoverme.domain.like.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.like.dto.LikeResponse;
import starsoverme.domain.like.service.LikeService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/posts/{postId}/likes")
public class LikeController {
    private final LikeService likeService;

    // 좋아요 등록
    @PostMapping
    public ResponseEntity<LikeResponse> likePost(
            @PathVariable Long postId,
            @AuthenticationPrincipal Long loginUserId
    ) {
        LikeResponse response = likeService.likePost(postId, loginUserId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 좋아요 취소
    @DeleteMapping
    public ResponseEntity<LikeResponse> unlikePost(
            @PathVariable Long postId,
            @AuthenticationPrincipal Long loginUserId
    ) {
        return ResponseEntity.ok(likeService.unlikePost(postId, loginUserId));
    }
}
