package kakaotechbootcamp.communityservice.service;

import com.querydsl.core.Tuple;
import com.querydsl.jpa.impl.JPAQueryFactory;
import kakaotechbootcamp.communityservice.dto.CommentItemResponse;
import kakaotechbootcamp.communityservice.dto.PostDetailResponse;
import kakaotechbootcamp.communityservice.dto.PostImageDTO;
import kakaotechbootcamp.communityservice.dto.PostSummaryResponse;
import kakaotechbootcamp.communityservice.entity.*;
import kakaotechbootcamp.communityservice.exception.BadRequestException;
import kakaotechbootcamp.communityservice.repository.CommentRepository;
import kakaotechbootcamp.communityservice.repository.PostInfoRepository;
import kakaotechbootcamp.communityservice.service.LikePostService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// NOTE: 게시판 불러오기 기능
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JoinQuerydslService {
    private final JPAQueryFactory queryFactory;
    private final LikePostService likePostService;
    private final PostService postService;
    private final PostInfoRepository postInfoRepository;
    private final CommentRepository commentRepository;


    public List<PostSummaryResponse> listRecentPosts() {
        QPost p = QPost.post;
        QUser u = QUser.user;
        
        // Post 목록 조회
        List<Post> posts = queryFactory.selectFrom(p)
                .join(p.author, u).fetchJoin()
                .orderBy(p.createdTime.desc(), p.id.desc())
                .limit(30)
                .fetch();
        
        // Post ID 목록 추출
        List<Long> postIds = posts.stream()
                .map(Post::getId)
                .toList();
        
        // PostInfo를 한 번에 조회 (Map으로 변환)
        Map<Long, PostInfo> postInfoMap = postInfoRepository.findAllById(postIds)
                .stream()
                .collect(Collectors.toMap(PostInfo::getId, info -> info));
        
        // 댓글 수를 한 번에 조회 (각 Post별 댓글 수)
        Map<Long, Long> commentCountMap = postIds.stream()
                .collect(Collectors.toMap(
                        postId -> postId,
                        postId -> (long) commentRepository.countByPost_Id(postId)
                ));
        
        // 좋아요 수를 한 번에 조회
        Map<Long, Long> likeCountMap = postIds.stream()
                .collect(Collectors.toMap(
                        postId -> postId,
                        postId -> likePostService.getLikeCount(postId)
                ));

        return posts.stream()
                .map(post -> {
                    Long postId = post.getId();
                    PostInfo postInfo = postInfoMap.get(postId);
                    
                    long viewCount = postInfo != null ? postInfo.getViewCount() : 0;
                    long likeCount = likeCountMap.getOrDefault(postId, 0L);
                    long commentsCount = commentCountMap.getOrDefault(postId, 0L);
                    
                    return new PostSummaryResponse(
                            post.getId(),
                            post.getTitle(),
                            post.getCreatedTime(),
                            post.getAuthor().getNickname(),
                            post.getAuthor().getProfilePicture(),
                            viewCount,
                            likeCount,
                            commentsCount
                    );
                })
                .toList();
    }

    //    NOTE: 게시글 상세보기
    public PostDetailResponse getPostDetailWithComments(Long postId, Long cursor, int size, Long currentUserId) {
        QPost p = QPost.post;
        QUser u  = QUser.user;

        // 1) 게시글 + 작성자 (fetchJoin으로 N+1 방지)
        // 명시적으로 모든 필드를 선택하여 content 필드가 포함되도록 함
        Post post = queryFactory
                .select(p)
                .from(p)
                .join(p.author, u).fetchJoin()
                .where(p.id.eq(postId))
                .fetchOne();

        if (post == null) throw new BadRequestException("post not found");
        
        // 디버깅: content 필드 확인
        String contentValue = post.getContent();
        System.out.println("[JoinQuerydslService] Post 객체 조회 완료");
        System.out.println("[JoinQuerydslService] Post ID: " + post.getId());
        System.out.println("[JoinQuerydslService] Post Title: " + post.getTitle());
        System.out.println("[JoinQuerydslService] Post Content is null? " + (contentValue == null));
        System.out.println("[JoinQuerydslService] Post Content length: " + (contentValue != null ? contentValue.length() : 0));
        if (contentValue != null && contentValue.length() > 0) {
            System.out.println("[JoinQuerydslService] Post Content (처음 100자): " + contentValue.substring(0, Math.min(100, contentValue.length())));
        }

        // 2) 이미지 목록 (정렬: position ASC, id ASC)
        QPostImage pi = QPostImage.postImage;
        List<PostImage> images = queryFactory.selectFrom(pi)
                .where(pi.post.id.eq(postId))
                .orderBy(pi.position.asc(), pi.id.asc())
                .fetch();

        var imageDtos = images.stream()
                .map(img -> new PostImageDTO(img.getId(), img.getImageUrl(), img.getPosition()))
                .toList();

        // 3) 댓글 무한스크롤 (ASC, cursor > id)
        QComment c = QComment.comment;
        List<Comment> cmts = queryFactory.selectFrom(c)
                .join(c.author, u).fetchJoin()
                .where(
                        c.post.id.eq(postId),
                        cursor != null ? c.id.gt(cursor) : null
                )
                .orderBy(c.id.asc())
                .limit(size + 1) // hasNext 판별 위해 +1
                .fetch();

        boolean hasNext = cmts.size() > size;
        if (hasNext) cmts = cmts.subList(0, size);

        Long nextCursor = cmts.isEmpty() ? null : cmts.get(cmts.size() - 1).getId();

        var commentDtos = cmts.stream()
                .map(cm -> new CommentItemResponse(
                        cm.getContent(),
                        cm.getCreatedTime(),
                        cm.isEdited(),
                        cm.getAuthor().getNickname(),
                        cm.getAuthor().getProfilePicture()
                ))
                .toList();

        // 4) 좋아요 정보 조회
        long likeCount = likePostService.getLikeCount(postId);
        boolean isLiked = likePostService.isLiked(postId, currentUserId);

        // 5) 조회수 증가 및 조회
        // 조회수는 읽기 전용 트랜잭션이므로 별도 트랜잭션으로 증가
        long viewCount = postService.getViewCount(postId);
        // 조회수 증가는 별도 메서드에서 처리 (트랜잭션 분리 필요)

        // 디버깅: content 값 확인
        String postContent = post.getContent();
        System.out.println("[JoinQuerydslService] post.getContent() 결과: " + (postContent != null ? "NOT NULL (길이: " + postContent.length() + ")" : "NULL"));
        System.out.println("[JoinQuerydslService] post.getContent() 값 (처음 100자): " + (postContent != null ? postContent.substring(0, Math.min(100, postContent.length())) : "NULL"));

        // 6) 통합 응답
        PostDetailResponse response = new PostDetailResponse(
                post.getId(),
                post.getTitle(),
                postContent, // 명시적으로 변수 사용
                post.getCreatedTime(),
                post.getAuthor().getId(), // 작성자 ID 추가
                post.getAuthor().getNickname(),
                post.getAuthor().getProfilePicture(),
                imageDtos,
                commentDtos,
                nextCursor,
                hasNext,
                likeCount,
                isLiked,
                viewCount
        );
        
        // 디버깅: 생성된 응답 확인
        System.out.println("[JoinQuerydslService] PostDetailResponse 생성 완료. content 필드: " + (response.content() != null ? "NOT NULL (길이: " + response.content().length() + ")" : "NULL"));
        
        return response;
    }
}
