package kakaotechbootcamp.communityservice.dto;

import java.time.LocalDateTime;
import java.util.List;

public record PostDetailResponse(
        Long id,
        String title,
        String content,
        LocalDateTime createdTime,
        Long authorId,
        String authorNickname,
        String authorProfilePicture,
        List<PostImageDTO> images,
        List<CommentItemResponse> comments,
        Long nextCursor,
        boolean hasNext,
        long likeCount,
        boolean isLiked,
        long viewCount
) {}