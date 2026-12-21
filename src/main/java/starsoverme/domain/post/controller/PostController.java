package starsoverme.domain.post.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.post.dto.PostDetailResponse;
import starsoverme.domain.post.service.PostService;
import starsoverme.domain.post.dto.PostListResponse;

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
}