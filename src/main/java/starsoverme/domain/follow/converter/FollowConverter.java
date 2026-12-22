package starsoverme.domain.follow.converter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import starsoverme.domain.auth.service.AuthService;
import starsoverme.domain.follow.dto.FollowResponse;
import starsoverme.domain.follow.entity.FollowEntity;

@RequiredArgsConstructor
@Service
public class FollowConverter {

    private final AuthService authService;

    public FollowEntity toEntity(Long fromUserId, Long toUserId) {
        return FollowEntity.builder()
                .fromUserId(fromUserId)
                .toUserId(toUserId)
                .build();
    }

    public FollowResponse toFollowerResponse(FollowEntity followEntity) {
        String nickname = authService.getNickname(followEntity.getFromUserId());

        return FollowResponse.builder()
                .userId(followEntity.getFromUserId())
                .nickname(nickname)
                .build();
    }
}
