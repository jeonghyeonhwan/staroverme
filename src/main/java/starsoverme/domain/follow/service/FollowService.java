package starsoverme.domain.follow.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.follow.converter.FollowConverter;
import starsoverme.domain.follow.dto.FollowResponse;
import starsoverme.domain.follow.entity.FollowEntity;
import starsoverme.domain.follow.repository.FollowRepository;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class FollowService {
    private final FollowRepository followRepository;
    private final FollowConverter followConverter;
    // TODO : AuthService
    private final AuthRepository authRepository;

    @Transactional
    public void createFollow(Long userId, Long followerId) {
        if(userId.equals(followerId)){
            log.warn("자기 자신 팔로우 금지");
            return;
        }

        if(followRepository.existsByFollowingIdAndFollowerId(userId, followerId)) {
            log.warn("이미 팔로우 한 유저입니다");
            return;
        }

        // TODO : 없는 회원 팔로우 처리 로직 처리 - 작성자 : 정현환

        FollowEntity followEntity = followConverter.toEntity(userId, followerId);
        followRepository.save(followEntity);

        log.info("{} 님이 {}님을 팔로우", userId, followerId);

        // TODO : 이벤트 발행 - 작성자 정현환
    }

    @Transactional(readOnly = true)
    public List<FollowResponse> getFollowers(Long userId) {
        List<FollowEntity> followList = followRepository.findByFollowingIdOrderByFollowedAtDesc(userId);

        return followList.stream()
                .map(followConverter::toResponse)
                .toList();

    }
}
