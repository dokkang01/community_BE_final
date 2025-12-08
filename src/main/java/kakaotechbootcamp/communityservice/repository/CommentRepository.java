package kakaotechbootcamp.communityservice.repository;

import kakaotechbootcamp.communityservice.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    void deleteByPost_Id(Long postId);
    long countByPost_Id(Long postId);
}
