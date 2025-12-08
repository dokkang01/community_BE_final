package kakaotechbootcamp.communityservice.controller;

import kakaotechbootcamp.communityservice.entity.Post;
import kakaotechbootcamp.communityservice.service.PostService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {
    private final PostService postService;
    @PostMapping
    public PostResponse create(@RequestBody CreatePostRequest request) {
        // postImage를 List<String>으로 변환
        List<String> imageUrls = null;
        if (request.postImage != null) {
            if (request.postImage instanceof List) {
                @SuppressWarnings("unchecked")
                List<Object> imageList = (List<Object>) request.postImage;
                imageUrls = imageList.stream()
                    .filter(item -> item != null)
                    .map(Object::toString)
                    .filter(url -> !url.trim().isEmpty())
                    .toList();
            } else if (request.postImage instanceof String) {
                String singleUrl = (String) request.postImage;
                if (!singleUrl.trim().isEmpty()) {
                    imageUrls = List.of(singleUrl);
                }
            }
        }
        
        Post post = postService.create(request.authorId, request.title, request.content, imageUrls);
        return PostResponse.of(post);
    }

    @GetMapping("/{id}")
    public PostResponse get(@PathVariable Long id) {
        return PostResponse.of(postService.findById(id));
    }

    @PatchMapping("/{id}")
    public PostResponse update(@PathVariable Long id, @RequestBody UpdatePostRequest request) {
        Post updatedPost = postService.update(id, request.title, request.content);
        return PostResponse.of(updatedPost);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        postService.delete(id);
    }

    @Data
    public static class UpdatePostRequest {
        private String title;
        private String content;
    }

    @Data
    public static class CreatePostRequest {
        public Object postImage;
        private Long authorId;
        private String title;
        private String content;
    }

    @Data
    public static class PostResponse {
        private Long id;
        private String title;
        private String content;
        private Long authorId;
        private String authorNickname;

        public static PostResponse of(Post post) {
            return new PostResponse(post.getId(), post.getTitle(), post.getContent(),
                    post.getAuthor().getId(), post.getAuthor().getNickname());
        }

        public PostResponse(Long id, String title, String content, Long authorId, String authorNickname) {
            this.id = id;
            this.title = title;
            this.content = content;
            this.authorId = authorId;
            this.authorNickname = authorNickname;
        }
    }
}
