package kakaotechbootcamp.communityservice.dto;

import java.time.LocalDateTime;
import java.util.List;

public record PostDetailResponse(
        Long id,
        String title,
        LocalDateTime createdTime,
        String authorNickname,
        String authorProfilePicture,
        List<PostImageDTO> images,
        List<CommentItemResponse> comments,
        Long nextCursor,
        boolean hasNext,
        long likeCount,
        boolean isLiked
) {}