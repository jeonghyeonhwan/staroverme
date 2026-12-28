package starsoverme.domain.follow.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import starsoverme.common.event.NotificationCreatedEvent;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.service.AuthService;
import starsoverme.domain.follow.converter.FollowConverter;
import starsoverme.domain.follow.dto.FollowResponse;
import starsoverme.domain.follow.entity.FollowEntity;
import starsoverme.domain.follow.repository.FollowRepository;
import starsoverme.domain.notification.type.NotificationType;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FollowService {
    private final ApplicationEventPublisher publisher;
    private final FollowRepository followRepository;
    private final FollowConverter followConverter;
    private final AuthService authService;

    @Transactional
    public void createFollow(Long fromUserId, Long toUserId) {
        if (fromUserId == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }

        if(fromUserId.equals(toUserId)){
            throw new BusinessException(ErrorCode.SELF_FOLLOW);
        }

        if(followRepository.existsByFromUserIdAndToUserId(fromUserId, toUserId)) {
            throw new BusinessException(ErrorCode.DUPLICATE_FOLLOW);
        }

        AuthEntity toUser = authService.findById(toUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_USER));
        if (toUser.isWithdrawn()) {
            throw new BusinessException(ErrorCode.WITHDRAWN);
        }

        FollowEntity followEntity = followConverter.toEntity(fromUserId, toUserId);
        followRepository.save(followEntity);

        log.info("{} 님이 {}님을 팔로우", fromUserId, toUserId);

        publisher.publishEvent(NotificationCreatedEvent.builder()
                .receiverId(toUserId)
                .senderId(fromUserId)
                .type(NotificationType.FOLLOW)
                .build());

    }

    @Transactional(readOnly = true)
    public List<FollowResponse> getFollowers(Long userId) {
        List<FollowEntity> followList = followRepository.findFollowerList(userId);

        return followList.stream()
                .map(followConverter::toFollowerResponse)
                .toList();
    }

    @Transactional
    public void deleteFollow(Long fromUserId, Long toUserId) {
        if (fromUserId == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }

        FollowEntity follow = followRepository.findByFromUserIdAndToUserId(fromUserId, toUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_USER));

        followRepository.delete(follow);

        log.info("{} 님이 {}님을 언팔로우", fromUserId, toUserId);
    }
}
