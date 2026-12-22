package starsoverme.domain.follow.converter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.follow.dto.FollowResponse;
import starsoverme.domain.follow.entity.FollowEntity;

@RequiredArgsConstructor
@Service
public class FollowConverter {

    private final AuthRepository authRepository;

    public FollowEntity toEntity(Long fromUserId, Long toUserId) {
        return FollowEntity.builder()
                .fromUserId(fromUserId)
                .toUserId(toUserId)
                .build();
    }

    public FollowResponse toFollowerResponse(FollowEntity followEntity) {
        String nickname = authRepository.findById(followEntity.getFromUserId()).get().getNickname();
        if(nickname==null){
            return null;
        }

        return FollowResponse.builder()
                .userId(followEntity.getFromUserId())
                .nickname(nickname)
                .build();
    }
}
