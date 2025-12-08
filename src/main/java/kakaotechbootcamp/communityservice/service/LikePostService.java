package kakaotechbootcamp.communityservice.service;

import kakaotechbootcamp.communityservice.entity.LikePost;
import kakaotechbootcamp.communityservice.entity.Post;
import kakaotechbootcamp.communityservice.entity.User;
import kakaotechbootcamp.communityservice.exception.BadRequestException;
import kakaotechbootcamp.communityservice.repository.LikePostRepository;
import kakaotechbootcamp.communityservice.repository.PostRepository;
import kakaotechbootcamp.communityservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LikePostService {
    private final LikePostRepository likePostRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    /**
     * 게시글 좋아요 토글
     * 이미 좋아요가 있으면 취소, 없으면 추가
     * @return true: 좋아요 추가됨, false: 좋아요 취소됨
     */
    @Transactional
    public boolean toggleLike(Long postId, Long userId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new BadRequestException("게시글을 찾을 수 없습니다."));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BadRequestException("사용자를 찾을 수 없습니다."));

        boolean exists = likePostRepository.existsByPost_IdAndUser_Id(postId, userId);
        
        if (exists) {
            // 좋아요 취소
            likePostRepository.deleteByPost_IdAndUser_Id(postId, userId);
            return false;
        } else {
            // 좋아요 추가
            LikePost likePost = new LikePost(post, user);
            likePostRepository.save(likePost);
            return true;
        }
    }

    /**
     * 사용자가 게시글을 좋아요 했는지 확인
     */
    public boolean isLiked(Long postId, Long userId) {
        if (userId == null) return false;
        return likePostRepository.existsByPost_IdAndUser_Id(postId, userId);
    }

    /**
     * 게시글의 좋아요 수 조회
     */
    public long getLikeCount(Long postId) {
        return likePostRepository.countByPost_Id(postId);
    }
}
