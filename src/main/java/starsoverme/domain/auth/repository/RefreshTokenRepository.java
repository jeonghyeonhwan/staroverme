package starsoverme.domain.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.entity.TokenEntity;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<TokenEntity, Long> {

    // 토큰값이 일치하는 '리프레시 토큰' 테이블 레코드 + '유저'의 정보 묶어서 가져오기
    @Query("SELECT t FROM TokenEntity t JOIN FETCH t.user WHERE t.tokenValue = :tokenValue")
    Optional<TokenEntity> findByTokenValue(@Param("tokenValue") String tokenValue);

    // 리프레시 토큰 삭제_로그아웃
    void deleteByTokenValue(String tokenValue);

    // 리프레시 토큰 + 유저 삭제_회원 탈퇴
    void deleteByUser(AuthEntity user);
}
