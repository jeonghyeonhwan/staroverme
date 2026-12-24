package starsoverme.domain.map.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import starsoverme.domain.post.entity.PostPhotoEntity;
import starsoverme.domain.post.entity.PostStatus;
import starsoverme.domain.post.entity.PostVisibility;

import java.util.List;

public interface MapRepository extends JpaRepository<PostPhotoEntity, Long> {

    // 지도 인기 사진 마커 조회
    @Query("""
            SELECT pp FROM PostPhotoEntity pp
            JOIN FETCH pp.post p
            JOIN FETCH p.user
            WHERE p.status = :status
              AND p.visibility = :visibility
              AND pp.representative = TRUE
              AND p.latitude IS NOT NULL
              AND p.longitude IS NOT NULL
              AND (:regionId IS NULL OR p.regionId = :regionId)
            ORDER BY p.likeCount DESC,
                     p.viewCount DESC,
                     p.createdAt DESC,
                     p.postId DESC
            """)
    List<PostPhotoEntity> findPopularMarkers(
            @Param("status") PostStatus status,
            @Param("visibility") PostVisibility visibility,
            @Param("regionId") Long regionId,
            Pageable pageable
    );
}