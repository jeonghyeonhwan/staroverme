package starsoverme.domain.follow.converter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.follow.dto.FollowResponse;
import starsoverme.domain.follow.entity.FollowEntity;

import java.time.LocalDateTime;

@RequiredArgsConstructor
@Service
public class FollowConverter {

    private final AuthRepository authRepository;

    public FollowEntity toEntity(Long userId, Long followerId) {
        return FollowEntity.builder()
                .followerId(followerId)
                .followingId(userId)
                .build();
    }


    public FollowResponse toResponse(FollowEntity followEntity) {
        String nickname = authRepository.findById(followEntity.getFollowerId()).get().getNickname();
        if(nickname==null){
            return null;
        }

        return FollowResponse.builder()
                .followerId(followEntity.getFollowerId())
                .nickname(nickname)
                .build();
    }
}
