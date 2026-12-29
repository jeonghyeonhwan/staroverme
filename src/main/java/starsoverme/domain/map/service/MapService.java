// 지도 기능 주석 작성자 : 정몽현, 작성일 : 2026-12-24
package starsoverme.domain.map.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.follow.repository.FollowRepository;
import starsoverme.domain.map.converter.MapConverter;
import starsoverme.domain.map.dto.MapPhotoMarkerResponse;
import starsoverme.domain.map.dto.MapPostMarkerResponse;
import starsoverme.domain.map.dto.MapRegionResponse;
import starsoverme.domain.map.entity.MapVisibility;
import starsoverme.domain.map.entity.PersonalMapEntity;
import starsoverme.domain.map.repository.MapRepository;
import starsoverme.domain.map.repository.PersonalMapRepository;
import starsoverme.domain.post.entity.PostPhotoEntity;
import starsoverme.domain.post.entity.PostStatus;
import starsoverme.domain.post.entity.PostVisibility;
import starsoverme.domain.region.repository.RegionRepository;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MapService {

    private final MapRepository mapRepository;
    private final RegionRepository regionRepository;
    private final PersonalMapRepository personalMapRepository;
    private final AuthRepository authRepository;
    private final FollowRepository followRepository;

    // 지역 필터와 지도 이동에 사용할 대표 좌표
    @Transactional(readOnly = true)
    public List<MapRegionResponse> getRegions() {
        return regionRepository.findAll(Sort.by("regionId")).stream()
                .map(MapConverter::toRegionResponse)
                .toList();
    }

    // 전국은 지역별 인기 사진 한 장, 특정 지역은 공개 게시글의 모든 사진
    @Transactional(readOnly = true)
    public List<MapPostMarkerResponse> getPopularMarkers(Long regionId) {

        List<PostPhotoEntity> photoList = regionId == null
                ? mapRepository.findNationalMarkers(PostStatus.NORMAL, PostVisibility.PUBLIC)
                : mapRepository.findRegionMarkers(PostStatus.NORMAL, PostVisibility.PUBLIC, regionId);

        return photoList.stream()
                .map(MapConverter::toMarkerResponse)
                .toList();
    }

    // 내 촬영 지도를 쓸 수 있는 등급인지 확인 (유료 회원, 관리자)
    @Transactional(readOnly = true)
    public boolean canUseArchive(Long userId) {
        return authRepository.findById(userId).filter(this::canManage).isPresent();
    }

    @Transactional(readOnly = true)
    public List<MapPhotoMarkerResponse> getArchivePhotos(Long userId) {
        requireManager(activeMember(userId));
        return mapRepository.findArchivePhotos(userId, PostStatus.NORMAL).stream()
                .map(MapConverter::toArchivePhoto)
                .toList();
    }

    @Transactional
    public boolean updateMapVisibility(Long userId, Long photoId, boolean mapVisible) {
        requireManager(activeMember(userId));
        var photo = mapRepository.findArchivePhoto(userId, photoId, PostStatus.NORMAL);
        if (photo.isEmpty()) {
            return false;
        }
        photo.get().changeMapVisible(mapVisible);
        return true;
    }

    @Transactional(readOnly = true)
    public MapVisibility getArchiveVisibility(Long userId) {
        requireManager(activeMember(userId));
        return visibilityOf(userId);
    }

    @Transactional
    public void changeArchiveVisibility(Long userId, MapVisibility visibility) {
        if (visibility == null) throw new BusinessException(ErrorCode.INVALID_MAP_VISIBILITY);
        AuthEntity owner = personalMapRepository.lockOwner(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.LOGIN_REQUIRED));
        requireManager(owner);
        personalMapRepository.findFirstByUserIdOrderByMapIdDesc(userId).ifPresentOrElse(
                map -> map.changeVisibility(visibility),
                () -> personalMapRepository.save(new PersonalMapEntity(userId, visibility))
        );
    }

    @Transactional(readOnly = true)
    public List<MapPhotoMarkerResponse> getSharedPhotos(Long viewerId, Long ownerId) {
        AuthEntity viewer = activeMember(viewerId);
        boolean mine = viewerId.equals(ownerId);
        AuthEntity owner = mine ? viewer : authRepository.findById(ownerId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_PERSONAL_MAP));
        if (!"ACTIVE".equals(owner.getStatus()) || !canManage(owner)) {
            throw new BusinessException(ErrorCode.NOT_FOUND_PERSONAL_MAP);
        }
        MapVisibility visibility = visibilityOf(ownerId);
        boolean following = !mine && followRepository.existsByFromUserIdAndToUserId(viewerId, ownerId);
        if (!mine && visibility == MapVisibility.PRIVATE) {
            throw new BusinessException(ErrorCode.MAP_ACCESS_DENIED);
        }
        // 팔로우하면 볼 수 있는 지도에만 팔로우 안내를 붙임
        if (!mine && visibility == MapVisibility.FOLLOWER && !following) {
            throw new BusinessException(ErrorCode.MAP_ACCESS_DENIED,
                    ErrorCode.MAP_ACCESS_DENIED.getMessage() + " 촬영 지도를 열람하려면 팔로우해 주세요.");
        }

        // 지도 전체 공개 시에도 게시글 공개 범위와 사진별 숨김 설정 유지
        return mapRepository.findArchivePhotos(ownerId, PostStatus.NORMAL).stream()
                .filter(PostPhotoEntity::isMapVisible)
                .filter(photo -> mine || photo.getPost().getVisibility() == PostVisibility.PUBLIC
                        || (following && photo.getPost().getVisibility() == PostVisibility.FOLLOWER))
                .map(MapConverter::toArchivePhoto)
                .toList();
    }

    private MapVisibility visibilityOf(Long ownerId) {
        return personalMapRepository.findFirstByUserIdOrderByMapIdDesc(ownerId)
                .map(PersonalMapEntity::getVisibility).orElse(MapVisibility.PRIVATE);
    }

    private AuthEntity activeMember(Long userId) {
        return authRepository.findById(userId).filter(user -> "ACTIVE".equals(user.getStatus()))
                .orElseThrow(() -> new BusinessException(ErrorCode.LOGIN_REQUIRED));
    }

    private boolean canManage(AuthEntity user) {
        return "PREMIUM".equals(user.getRole()) || "ADMIN".equals(user.getRole());
    }

    private void requireManager(AuthEntity user) {
        if (!"ACTIVE".equals(user.getStatus())) throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        if (!canManage(user)) throw new BusinessException(ErrorCode.MAP_SUBSCRIPTION_REQUIRED);
    }
}
