package starsoverme.domain.post.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.post.entity.PostPhotoEntity;

import java.util.List;

public interface PostPhotoRepository extends JpaRepository<PostPhotoEntity, Long> {

    // 게시글의 사진 목록
    List<PostPhotoEntity> findByPost_PostIdOrderByRepresentativeDescPhotoIdAsc(Long postId);

    // 게시글 썸네일
    List<PostPhotoEntity> findByPost_PostIdInAndRepresentativeTrue(List<Long> postIdList);
}