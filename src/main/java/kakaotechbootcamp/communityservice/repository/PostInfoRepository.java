package kakaotechbootcamp.communityservice.repository;

import kakaotechbootcamp.communityservice.entity.PostInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PostInfoRepository extends JpaRepository<PostInfo, Long> {
    Optional<PostInfo> findByPost_Id(Long postId);
}

