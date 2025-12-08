package kakaotechbootcamp.communityservice.controller;

import kakaotechbootcamp.communityservice.service.LikePostService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts/{postId}/likes")
@RequiredArgsConstructor
public class LikePostController {
    private final LikePostService likePostService;

    /**
     * 게시글 좋아요 토글
     * POST: 좋아요 추가/취소
     */
    @PostMapping
    @ResponseStatus(HttpStatus.OK)
    public LikeResponse toggleLike(@PathVariable Long postId, @RequestBody LikeRequest request) {
        boolean isLiked = likePostService.toggleLike(postId, request.getUserId());
        long likeCount = likePostService.getLikeCount(postId);
        
        return new LikeResponse(isLiked, likeCount);
    }

    /**
     * 게시글 좋아요 상태 조회
     */
    @GetMapping
    public LikeResponse getLikeStatus(@PathVariable Long postId, @RequestParam(required = false) Long userId) {
        boolean isLiked = userId != null ? likePostService.isLiked(postId, userId) : false;
        long likeCount = likePostService.getLikeCount(postId);
        
        return new LikeResponse(isLiked, likeCount);
    }

    @Data
    public static class LikeRequest {
        private Long userId;
    }

    @Data
    public static class LikeResponse {
        private final boolean isLiked;
        private final long likeCount;

        public LikeResponse(boolean isLiked, long likeCount) {
            this.isLiked = isLiked;
            this.likeCount = likeCount;
        }
    }
}

