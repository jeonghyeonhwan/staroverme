package starsoverme.domain.post.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import starsoverme.domain.post.entity.PostHashtagEntity;

import java.util.List;

public interface PostHashtagRepository extends JpaRepository<PostHashtagEntity, Long> {

    // 게시글에 달린 해시태그 연결 목록
    List<PostHashtagEntity> findByPost_PostId(Long postId);

    // 게시글의 해시태그 연결을 한 번에 삭제
    @Modifying
    @Query("DELETE FROM PostHashtagEntity ph WHERE ph.post.postId = :postId")
    void deleteAllByPostId(@Param("postId") Long postId);
}