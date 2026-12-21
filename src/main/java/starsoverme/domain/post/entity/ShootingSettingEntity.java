package starsoverme.domain.post.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "shooting_setting")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShootingSettingEntity {
    @Id
    private Long postId;

    private String camera;
    private String lens;
    private Integer iso;
    private String aperture;
    private String shutterSpeed;
    private String focalLength;

    @Builder
    private ShootingSettingEntity(
            Long postId,
            String camera,
            String lens,
            Integer iso,
            String aperture,
            String shutterSpeed,
            String focalLength
    ) {
        this.postId = postId;
        this.camera = camera;
        this.lens = lens;
        this.iso = iso;
        this.aperture = aperture;
        this.shutterSpeed = shutterSpeed;
        this.focalLength = focalLength;
    }

    // 촬영 설정값 수정
    public void update(
            String camera,
            String lens,
            Integer iso,
            String aperture,
            String shutterSpeed,
            String focalLength
    ) {
        this.camera = camera;
        this.lens = lens;
        this.iso = iso;
        this.aperture = aperture;
        this.shutterSpeed = shutterSpeed;
        this.focalLength = focalLength;
    }
}