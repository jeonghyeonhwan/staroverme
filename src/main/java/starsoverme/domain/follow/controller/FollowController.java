package starsoverme.domain.follow.controller;


import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.follow.dto.FollowResponse;
import starsoverme.domain.follow.service.FollowService;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/follows")
public class FollowController {

    private final FollowService followService;


    @GetMapping("/get-followers")
    public List<FollowResponse> getFollowers(
            @Parameter(hidden = true)
            @AuthenticationPrincipal Long userId
    ) {
        return followService.getFollowers(userId);
    }

    @PostMapping("/create/{toUserId}")
    public void createFollow(
            @Parameter(hidden = true)
            @AuthenticationPrincipal Long userId,
            @PathVariable Long toUserId
    ) {
        followService.createFollow(userId, toUserId);
    }

    @DeleteMapping("/delete/{toUserId}")
    public void deleteFollow(
            @Parameter(hidden = true)
            @AuthenticationPrincipal Long userId,
            @PathVariable Long toUserId
    ) {
        followService.deleteFollow(userId, toUserId);
    }


}
