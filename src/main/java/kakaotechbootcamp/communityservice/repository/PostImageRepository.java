package kakaotechbootcamp.communityservice.repository;

import kakaotechbootcamp.communityservice.entity.PostImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PostImageRepository extends JpaRepository<PostImage, Long> {
    void deleteByPost_Id(Long postId);
}

