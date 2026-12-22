package starsoverme.domain.post.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.util.UriUtils;
import starsoverme.domain.post.dto.PostDetailResponse;
import starsoverme.domain.post.service.PostService;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.nio.charset.StandardCharsets;
import java.util.Map;

//게시판 화면
@Controller
@RequiredArgsConstructor
@RequestMapping("/posts")
public class PostViewController {

    private final PostService postService;
    @Value("${kakao.javascript-key}")
    private String kakaoJavascriptKey;

    //게시글 목록
    @GetMapping
    public String postList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long regionId,
            @RequestParam(defaultValue = "latest") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "false") boolean followOnly,
            @AuthenticationPrincipal Long loginUserId,
            Model model
    ) {
        model.addAttribute("result",
                postService.getPostList(keyword, regionId, sort, page, followOnly, loginUserId));
        model.addAttribute("keyword", keyword);
        model.addAttribute("regionId", regionId);
        model.addAttribute("sort", sort);
        model.addAttribute("followOnly", followOnly);
        return "post/list";
    }

    //게시글 작성
    @GetMapping("/new")
    public String postCreateForm(@AuthenticationPrincipal Long loginUserId, Model model) {
        if (loginUserId == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }
        model.addAttribute("kakaoJavascriptKey", kakaoJavascriptKey);
        return "post/form";
    }


    //게시글 상세
    @GetMapping("/{postId}")
    public String postDetail(
            @PathVariable Long postId,
            @AuthenticationPrincipal Long loginUserId,
            Model model
    ) {
        model.addAttribute("post", postService.getPostDetail(postId, loginUserId));
        return "post/detail";
    }

    @GetMapping("/{postId}/edit")
    public String postEditForm(
            @PathVariable Long postId,
            @AuthenticationPrincipal Long loginUserId,
            Model model
    ) {
        if (loginUserId == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }

        PostDetailResponse post = postService.getPostDetail(postId, loginUserId);
        if (!post.isOwner()) {
            return "redirect:/posts/" + postId;
        }

        model.addAttribute("post", post);
        model.addAttribute("kakaoJavascriptKey", kakaoJavascriptKey);
        return "post/form";
    }

    @ExceptionHandler(BusinessException.class)
    public ModelAndView handleBusiness(BusinessException e, HttpServletRequest request) {
        ErrorCode errorCode = e.getErrorCode();

        if (errorCode == ErrorCode.LOGIN_REQUIRED) {
            String query = request.getQueryString();
            String path = request.getRequestURI() + (query == null ? "" : "?" + query);
            return new ModelAndView("redirect:/login?redirect=" + UriUtils.encode(path, StandardCharsets.UTF_8));
        }
        return new ModelAndView("post/error", Map.of("message", errorCode.getMessage()), errorCode.getStatus());
    }
}
