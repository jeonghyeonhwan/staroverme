package starsoverme.domain.post.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import starsoverme.domain.post.dto.PostCreateRequest;
import starsoverme.domain.post.dto.PostCreateResponse;
import starsoverme.domain.post.dto.PostDetailResponse;
import starsoverme.domain.post.dto.PostLikeResponse;
import starsoverme.domain.post.dto.PostListResponse;
import starsoverme.domain.post.dto.PostReportRequest;
import starsoverme.domain.post.dto.PostUpdateRequest;
import starsoverme.domain.post.service.PostService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    // 게시글 상세 조회
    @GetMapping("/{postId}")
    public ResponseEntity<PostDetailResponse> getPostDetail(
            @PathVariable Long postId,
            @AuthenticationPrincipal Long loginUserId
    ) {
        return ResponseEntity.ok(postService.getPostDetail(postId, loginUserId));
    }

    // 게시글 목록 조회
    @GetMapping
    public ResponseEntity<PostListResponse> getPostList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long regionId,
            @RequestParam(defaultValue = "latest") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "false") boolean followOnly,
            @AuthenticationPrincipal Long loginUserId
    ) {
        return ResponseEntity.ok(postService.getPostList(keyword, regionId, sort, page, followOnly, loginUserId));
    }

    // 게시글 작성
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PostCreateResponse> createPost(
            @RequestPart("request") @Valid PostCreateRequest request,
            @RequestPart(value = "representativePhoto", required = false) MultipartFile representativePhoto,
            @RequestPart(value = "photoList", required = false) List<MultipartFile> photoList,
            @AuthenticationPrincipal Long loginUserId
    ) {
        PostCreateResponse response = postService.createPost(
                request,
                representativePhoto,
                photoList,
                loginUserId
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 게시글 수정
    @PutMapping(value = "/{postId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> updatePost(
            @PathVariable Long postId,
            @RequestPart("request") @Valid PostUpdateRequest request,
            @RequestPart(value = "representativePhoto", required = false) MultipartFile representativePhoto,
            @RequestPart(value = "photoList", required = false) List<MultipartFile> photoList,
            @AuthenticationPrincipal Long loginUserId
    ) {
        postService.updatePost(
                postId,
                request,
                representativePhoto,
                photoList,
                loginUserId
        );
        return ResponseEntity.ok().build();
    }

    // 게시글 삭제
    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> deletePost(
            @PathVariable Long postId,
            @AuthenticationPrincipal Long loginUserId
    ) {
        postService.deletePost(postId, loginUserId);
        return ResponseEntity.noContent().build();
    }

    // 좋아요 등록
    @PostMapping("/{postId}/likes")
    public ResponseEntity<PostLikeResponse> likePost(
            @PathVariable Long postId,
            @AuthenticationPrincipal Long loginUserId
    ) {
        PostLikeResponse response = postService.likePost(postId, loginUserId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 좋아요 취소
    @DeleteMapping("/{postId}/likes")
    public ResponseEntity<PostLikeResponse> unlikePost(
            @PathVariable Long postId,
            @AuthenticationPrincipal Long loginUserId
    ) {
        return ResponseEntity.ok(postService.unlikePost(postId, loginUserId));
    }

    // 게시글 신고
    @PostMapping("/{postId}/reports")
    public ResponseEntity<Void> reportPost(
            @PathVariable Long postId,
            @RequestBody @Valid PostReportRequest request,
            @AuthenticationPrincipal Long loginUserId
    ) {
        postService.reportPost(postId, request, loginUserId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}