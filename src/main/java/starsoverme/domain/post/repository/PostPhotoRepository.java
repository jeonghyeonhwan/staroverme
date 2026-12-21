package starsoverme.domain.post.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.post.entity.PostPhotoEntity;

import java.util.List;

public interface PostPhotoRepository extends JpaRepository<PostPhotoEntity, Long> {

    // 게시글의 사진 목록
    List<PostPhotoEntity> findByPost_PostIdOrderByPhotoIdAsc(Long postId);

    // 여러 게시글의 대표 사진을 한 번에 조회 (게시글 목록에 대표 사진 보이기)
    List<PostPhotoEntity> findByPost_PostIdInAndRepresentativeTrue(List<Long> postIdList);
}