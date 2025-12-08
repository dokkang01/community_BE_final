package kakaotechbootcamp.communityservice.dto;

import java.time.LocalDateTime;

public record PostSummaryResponse(
        Long id, 
        String title, 
        LocalDateTime createdTime, 
        String authorNickname,
        String authorProfilePicture,
        long viewCount,
        long likeCount,
        long commentsCount
) {}
