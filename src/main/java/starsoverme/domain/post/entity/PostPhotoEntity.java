package starsoverme.domain.post.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
import starsoverme.domain.auth.entity.AuthEntity;

@Entity
@Table(name = "post_photo")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PostPhotoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long photoId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id")
    private PostEntity post;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private AuthEntity user;

    @Column(nullable = false, length = 500)
    private String filePath;

    @Column(name = "is_representative")
    private boolean representative;

    @Column(name = "is_map_visible")
    private boolean mapVisible;
    @Column(length = 30)
    private String sido;
    @Column(length = 30)
    private String sigungu;

    @Builder
    private PostPhotoEntity(
            PostEntity post,
            AuthEntity user,
            String filePath,
            boolean representative,
            String sido,
            String sigungu
    ) {
        this.post = post;
        this.user = user;
        this.filePath = filePath;
        this.representative = representative;
        this.mapVisible = true;
        this.sido = sido;
        this.sigungu = sigungu;
    }

    public void changeMapVisible(boolean mapVisible) {
        this.mapVisible = mapVisible;
    }

    // 대표 사진 여부 변경
    public void changeRepresentative(boolean representative) {
        this.representative = representative;
    }
}
