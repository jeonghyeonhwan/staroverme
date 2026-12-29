package starsoverme.domain.post.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.DynamicUpdate;
import starsoverme.domain.auth.entity.AuthEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@DynamicUpdate  // 바뀐 컬럼만 수정 (글 수정 중에 늘어난 좋아요·조회수를 덮어쓰지 않도록)
@Table(name = "post")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PostEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long postId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private AuthEntity user;

    private Long regionId;
    @Column(nullable = false, length = 100)
    private String title;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    private PostVisibility visibility;

    @Enumerated(EnumType.STRING)
    private PostStatus status;

    private String shootingLocationAddress;
    @Column(precision = 10, scale = 7)
    private BigDecimal latitude;
    @Column(precision = 10, scale = 7)
    private BigDecimal longitude;
    private LocalDateTime shootingDate;
    private int viewCount;
    private int likeCount;
    private LocalDateTime createdAt;

    @Builder
    private PostEntity(
            AuthEntity user,
            Long regionId,
            String title,
            String content,
            PostVisibility visibility,
            String shootingLocationAddress,
            BigDecimal latitude,
            BigDecimal longitude,
            LocalDateTime shootingDate
    ) {
        this.user = user;
        this.regionId = regionId;
        this.title = title;
        this.content = content;
        this.visibility = visibility;
        this.shootingLocationAddress = shootingLocationAddress;
        this.latitude = latitude;
        this.longitude = longitude;
        this.shootingDate = shootingDate;
        this.status = PostStatus.NORMAL;
        this.viewCount = 0;
        this.likeCount = 0;
        this.createdAt = LocalDateTime.now();
    }

    // 게시글 수정
    public void update(
            Long regionId,
            String title,
            String content,
            PostVisibility visibility,
            String shootingLocationAddress,
            BigDecimal latitude,
            BigDecimal longitude,
            LocalDateTime shootingDate
    ) {
        this.title = title;
        this.content = content;
        this.visibility = visibility;
        this.shootingLocationAddress = shootingLocationAddress;
        this.latitude = latitude;
        this.longitude = longitude;
        this.shootingDate = shootingDate;
        this.regionId = regionId;
    }

    // 좋아요 증가
    public void increaseLikeCount() {
        this.likeCount++;
    }

    // 좋아요 감소
    public void decreaseLikeCount() {
        if (this.likeCount > 0) {
            this.likeCount--;
        }
    }

    public void delete() {
        this.status = PostStatus.DELETED;
    }
    // 관리자 삭제 - 박도영
    public void deleteByAdmin() {
        if (this.status == PostStatus.NORMAL) {
            this.status = PostStatus.ADMIN_DELETED;
        }
    }

    public boolean isOwner(Long userId) {
        return this.user.getUserId().equals(userId);
    }
}