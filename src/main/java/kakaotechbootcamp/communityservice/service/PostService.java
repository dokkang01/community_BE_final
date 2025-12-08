package kakaotechbootcamp.communityservice.service;

import kakaotechbootcamp.communityservice.entity.Post;
import kakaotechbootcamp.communityservice.entity.PostImage;
import kakaotechbootcamp.communityservice.entity.User;
import kakaotechbootcamp.communityservice.repository.PostImageRepository;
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

    // 새로운 게시물 작성
    @Transactional
    public Post create(Long authorId, String title, String content, List<String> imageUrls) {
        User author = userRepository.findById(authorId).orElseThrow(() -> new IllegalArgumentException("user not found"));
        Post post = new Post(author, title, content);
        post = postRepository.save(post);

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
        postRepository.deleteById(id);
    }
}
