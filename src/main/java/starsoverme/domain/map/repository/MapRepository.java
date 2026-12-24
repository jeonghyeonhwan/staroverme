// 지도 기능 주석 작성자 : 정몽현, 작성일 : 2026-12-24
package starsoverme.domain.map.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import starsoverme.domain.post.entity.PostPhotoEntity;
import starsoverme.domain.post.entity.PostStatus;
import starsoverme.domain.post.entity.PostVisibility;

import java.util.List;
import java.util.Optional;

public interface MapRepository extends JpaRepository<PostPhotoEntity, Long> {

    @Query("""
            SELECT pp FROM PostPhotoEntity pp
            JOIN pp.post p
            WHERE pp.photoId = :photoId
              AND pp.user.userId = :userId
              AND p.user.userId = :userId
              AND p.status = :status
              AND p.latitude BETWEEN -90 AND 90
              AND p.longitude BETWEEN -180 AND 180
            """)
    Optional<PostPhotoEntity> findArchivePhoto(@Param("userId") Long userId,
                                               @Param("photoId") Long photoId,
                                               @Param("status") PostStatus status);

    @Query("""
            SELECT pp FROM PostPhotoEntity pp
            JOIN FETCH pp.post p
            WHERE pp.user.userId = :userId
              AND p.user.userId = :userId
              AND p.status = :status
              AND p.latitude BETWEEN -90 AND 90
              AND p.longitude BETWEEN -180 AND 180
            ORDER BY p.shootingDate DESC, p.postId DESC, pp.representative DESC, pp.photoId
            """)
    List<PostPhotoEntity> findArchivePhotos(@Param("userId") Long userId,
                                            @Param("status") PostStatus status);

    // 지역별로 공개 게시글의 대표 사진 중 1위만 조회
    @Query("""
            SELECT pp FROM PostPhotoEntity pp
            JOIN FETCH pp.post p
            JOIN FETCH p.user
            WHERE pp.photoId IN (
                SELECT ranked.id FROM (
                    SELECT photo.photoId AS id,
                           ROW_NUMBER() OVER (
                               PARTITION BY post.regionId
                               ORDER BY post.likeCount DESC, post.viewCount DESC,
                                        post.createdAt DESC, post.postId DESC, photo.photoId
                           ) AS positionInRegion
                    FROM PostPhotoEntity photo
                    JOIN photo.post post
                    WHERE post.status = :status
                      AND post.visibility = :visibility
                      AND photo.representative = TRUE
                      AND post.latitude BETWEEN -90 AND 90
                      AND post.longitude BETWEEN -180 AND 180
                      AND post.regionId IS NOT NULL
                ) ranked
                WHERE ranked.positionInRegion = 1
            )
            ORDER BY p.regionId
            """)
    List<PostPhotoEntity> findNationalMarkers(
            @Param("status") PostStatus status,
            @Param("visibility") PostVisibility visibility
    );

    // 지역 선택이나 확대 시 공개 게시글의 추가 사진까지 조회
    @Query("""
            SELECT pp FROM PostPhotoEntity pp
            JOIN FETCH pp.post p
            JOIN FETCH p.user
            WHERE p.regionId = :regionId
              AND p.status = :status
              AND p.visibility = :visibility
              AND p.latitude BETWEEN -90 AND 90
              AND p.longitude BETWEEN -180 AND 180
            ORDER BY p.likeCount DESC, p.viewCount DESC, p.createdAt DESC, p.postId DESC,
                     pp.representative DESC, pp.photoId
            """)
    List<PostPhotoEntity> findRegionMarkers(
            @Param("status") PostStatus status,
            @Param("visibility") PostVisibility visibility,
            @Param("regionId") Long regionId
    );
}
