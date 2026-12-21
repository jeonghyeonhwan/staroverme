package starsoverme.domain.follow.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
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
            @AuthenticationPrincipal Long userId
    ) {
        return followService.getFollowers(userId);
    }

    @PostMapping("/{followerId}")
    public void createFollow(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long followerId
    ) {
        followService.createFollow(userId, followerId);
    }


}
