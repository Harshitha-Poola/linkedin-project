package com.project.linkedIn.posts_service.controller;

import com.project.linkedIn.posts_service.servicee.PostsLikeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/posts")
@Slf4j
public class PostsLikeController {
    private final PostsLikeService postsLikeService;


    public PostsLikeController(PostsLikeService postsLikeService) {
        this.postsLikeService = postsLikeService;
    }

    @PostMapping("likes/{postId}")
    public ResponseEntity<Void> likingThePost(@PathVariable Long postId){
        postsLikeService.likingThePost(postId);
        return ResponseEntity.noContent().build();
    }
    @DeleteMapping("posts/{postId}")
    public ResponseEntity<Void> UnlikingThePost(@PathVariable Long postId,Long userId ){
        postsLikeService.UnlikingThePost(postId,1L);
        return ResponseEntity.noContent().build();
    }

}
