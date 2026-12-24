package starsoverme.domain.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Date;

// 리프레시 토큰
@Entity
@Table(name = "refresh_token")
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class TokenEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long tokenId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private AuthEntity user;    // status와 role을 바로 뽑아내기 위함 + userId

    @Column(nullable = false, length = 500, unique = true)
    private String tokenValue;

    @Column(nullable = false)
    private Date expiresAt;

    @Column(nullable = false)
    private Date issuedAt;

    @Builder
    public TokenEntity(
            String tokenValue,
            AuthEntity user,
            Date expiresAt,
            Date issuedAt
    ) {
        this.tokenValue = tokenValue;
        this.user = user;
        this.expiresAt = expiresAt;
        this.issuedAt = issuedAt;
    }
}
