package com.project.linkedIn.posts_service.event;


import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.jackson.Jacksonized;

@Data
@Builder
@Jacksonized
public class PostLikedEvent {
    Long postId;
    Long creatorId;
    Long likedByUserId;

    //{
    //	"postId": 1,
    //	"creatorId": 1,
    //	"likedByUserId": 2
    //}

//    {
//
//         "email":"saki@gmail.com",   //http://localhost:8081/api/v1/auth/login  // saki user id is 2
//            "password":"saki0987"
//    }

//    http://localhost:8081/api/v1/posts/likes/1  with heaader of saki user id 2 is liking the post id 1 we will get above json response





}
