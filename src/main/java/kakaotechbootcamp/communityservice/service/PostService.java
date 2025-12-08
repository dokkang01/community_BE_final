package kakaotechbootcamp.communityservice.service;

import kakaotechbootcamp.communityservice.entity.Post;
import kakaotechbootcamp.communityservice.entity.PostImage;
import kakaotechbootcamp.communityservice.entity.PostInfo;
import kakaotechbootcamp.communityservice.entity.User;
import kakaotechbootcamp.communityservice.repository.CommentRepository;
import kakaotechbootcamp.communityservice.repository.LikePostRepository;
import kakaotechbootcamp.communityservice.repository.PostImageRepository;
import kakaotechbootcamp.communityservice.repository.PostInfoRepository;
import kakaotechbootcamp.communityservice.repository.PostRepository;
import kakaotechbootcamp.communityservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostService {
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final PostImageRepository postImageRepository;
    private final PostInfoRepository postInfoRepository;
    private final CommentRepository commentRepository;
    private final LikePostRepository likePostRepository;

    // 새로운 게시물 작성
    @Transactional
    public Post create(Long authorId, String title, String content, List<String> imageUrls) {
        User author = userRepository.findById(authorId).orElseThrow(() -> new IllegalArgumentException("user not found"));
        Post post = new Post(author, title, content);
        post = postRepository.save(post);

        // PostInfo 초기화 (조회수, 좋아요 수, 댓글 수 관리)
        PostInfo postInfo = PostInfo.of(post);
        postInfoRepository.save(postInfo);

        // 이미지 저장
        if (imageUrls != null && !imageUrls.isEmpty()) {
            for (int i = 0; i < imageUrls.size(); i++) {
                String imageUrl = imageUrls.get(i);
                if (imageUrl != null && !imageUrl.trim().isEmpty()) {
                    PostImage postImage = new PostImage(post, imageUrl, i + 1);
                    postImageRepository.save(postImage);
                }
            }
        }

        return post;
    }
    
    /**
     * 게시글 조회수 증가
     */
    @Transactional
    public void incrementViewCount(Long postId) {
        PostInfo postInfo = postInfoRepository.findByPost_Id(postId)
                .orElseGet(() -> {
                    // PostInfo가 없으면 생성 (기존 게시글 호환성)
                    Post post = postRepository.findById(postId)
                            .orElseThrow(() -> new IllegalArgumentException("post not found"));
                    PostInfo newInfo = PostInfo.of(post);
                    return postInfoRepository.save(newInfo);
                });
        postInfo.addViews(1);
        postInfoRepository.save(postInfo);
    }
    
    /**
     * 게시글 조회수 조회
     */
    public long getViewCount(Long postId) {
        return postInfoRepository.findByPost_Id(postId)
                .map(info -> (long) info.getViewCount())
                .orElse(0L);
    }

    public Post findById(Long id) {
        return postRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("post not found"));
    }
//    게시글 수정
    @Transactional
    public Post update(Long id, String title, String content) {
        Post post = findById(id);
        if (title != null) {
            post.setTitle(title);
        }
        if (content != null) {
            post.setContent(content);
        }
        post.setEdited(true);
        return post;
    }
//    게시글 삭제
    @Transactional
    public void delete(Long id) {
        // 연관된 엔티티들을 먼저 삭제해야 외래 키 제약 조건 오류를 방지할 수 있습니다
        // 1. 댓글 삭제
        commentRepository.deleteByPost_Id(id);
        
        // 2. 좋아요 삭제
        likePostRepository.deleteByPost_Id(id);
        
        // 3. 이미지 삭제
        postImageRepository.deleteByPost_Id(id);
        
        // 4. PostInfo 삭제 (PostInfo의 id는 post_id와 동일하므로 deleteById 사용)
        postInfoRepository.deleteById(id);
        
        // 5. 마지막으로 Post 삭제
        postRepository.deleteById(id);
    }
}
