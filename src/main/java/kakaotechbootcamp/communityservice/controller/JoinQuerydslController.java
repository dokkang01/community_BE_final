package kakaotechbootcamp.communityservice.controller;

import kakaotechbootcamp.communityservice.dto.PostDetailResponse;
import kakaotechbootcamp.communityservice.dto.PostSummaryResponse;
import kakaotechbootcamp.communityservice.service.JoinQuerydslService;
import kakaotechbootcamp.communityservice.service.PostService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api/board")
public class JoinQuerydslController {
    private final JoinQuerydslService joinQuerydslService;
    private final PostService postService;

    public JoinQuerydslController(JoinQuerydslService joinQuerydslService, PostService postService) {
        this.joinQuerydslService = joinQuerydslService;
        this.postService = postService;
    }

    @GetMapping("/posts")
    public List<PostSummaryResponse> inner() {
        return joinQuerydslService.listRecentPosts();
    }

    @GetMapping("/posts/{postId}")
    public Map<String, Object> detail(@PathVariable Long postId,
                                      @RequestParam(required = false) Long cursor,
                                      @RequestParam(defaultValue = "20") int size,
                                      @RequestParam(required = false) Long userId) {
        // 조회수 증가 (게시글 상세 조회 시)
        postService.incrementViewCount(postId);
        
        PostDetailResponse detail = joinQuerydslService.getPostDetailWithComments(postId, cursor, size, userId);
        
        // 디버깅: 응답 생성 전 확인
        System.out.println("[JoinQuerydslController] PostDetailResponse.content(): " + (detail.content() != null ? "NOT NULL (길이: " + detail.content().length() + ")" : "NULL"));
        
        Map<String, Object> body = new HashMap<>();
        body.put("message", "post_detail");
        body.put("data", detail);
        
        // 디버깅: Map에 넣은 후 확인
        Object dataObj = body.get("data");
        if (dataObj instanceof PostDetailResponse) {
            PostDetailResponse dataResponse = (PostDetailResponse) dataObj;
            System.out.println("[JoinQuerydslController] Map에 넣은 후 content(): " + (dataResponse.content() != null ? "NOT NULL" : "NULL"));
        }
        
        return body;
    }
}
