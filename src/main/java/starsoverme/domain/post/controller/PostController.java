package starsoverme.domain.post.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
import starsoverme.domain.post.dto.PostListResponse;
import starsoverme.domain.post.dto.PostUpdateRequest;
import starsoverme.domain.post.service.PostService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    // 게시글 상세 조회
    // 나중에 loginUserId는 JWT에서 꺼내도록 교체!!! 까먹지말기!!!
    @GetMapping("/{postId}")
    public ResponseEntity<PostDetailResponse> getPostDetail(
            @PathVariable Long postId,
            @RequestParam(required = false) Long loginUserId
    ) {
        return ResponseEntity.ok(postService.getPostDetail(postId, loginUserId));
    }

    // 게시글 목록 조회
    @GetMapping
    public ResponseEntity<PostListResponse> getPostList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long regionId,
            @RequestParam(defaultValue = "latest") String sort,
            @RequestParam(defaultValue = "0") int page
    ) {
        return ResponseEntity.ok(postService.getPostList(keyword, regionId, sort, page));
    }

    // 게시글 작성
    // 로그인 기능 머지 후 loginUserId는 JWT에서 꺼내도록 교체!! 까먹지 말기!!
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PostCreateResponse> createPost(
            @RequestPart("request") @Valid PostCreateRequest request,
            @RequestPart("representativePhoto") MultipartFile representativePhoto,
            @RequestPart(value = "photoList", required = false) List<MultipartFile> photoList,
            @RequestParam Long loginUserId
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
    // TODO 로그인 기능 머지 후 loginUserId는 JWT에서 꺼내도록 교체
    @PutMapping("/{postId}")
    public ResponseEntity<Void> updatePost(
            @PathVariable Long postId,
            @RequestBody @Valid PostUpdateRequest request,
            @RequestParam Long loginUserId
    ) {
        postService.updatePost(postId, request, loginUserId);
        return ResponseEntity.ok().build();
    }

    // 게시글 삭제
    // TODO 로그인 기능 머지 후 loginUserId는 JWT에서 꺼내도록 교체
    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> deletePost(
            @PathVariable Long postId,
            @RequestParam Long loginUserId
    ) {
        postService.deletePost(postId, loginUserId);
        return ResponseEntity.noContent().build();
    }
}