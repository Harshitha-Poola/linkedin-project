package com.project.linkedIn.posts_service.event;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.jackson.Jacksonized;

@Data
@Builder
@Jacksonized
public class PostCreatedEvent {
    Long creatorId; // the user who created the post
    String content;
    Long postId;

//    {
//            "creatorId": 2,
//            "content": "regarding stratergies",
//            "postId": 6
//    }
}
