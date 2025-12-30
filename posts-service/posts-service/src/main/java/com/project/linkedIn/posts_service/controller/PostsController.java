package com.project.linkedIn.posts_service.controller;


import com.project.linkedIn.posts_service.auth.UserContextHolder;
import com.project.linkedIn.posts_service.dto.PostCreateRequestDto;
import com.project.linkedIn.posts_service.dto.PostDto;
import com.project.linkedIn.posts_service.entity.Post;
import com.project.linkedIn.posts_service.servicee.PostsService;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/posts")
@Slf4j
public class PostsController {

    private final PostsService postsService;



    public PostsController(PostsService postsService) {
        this.postsService = postsService;
    }
    @PostMapping
    public ResponseEntity<PostDto> createPost(@RequestBody PostCreateRequestDto postCreateRequestDto, HttpServletRequest httpServlet){
        PostDto postDto=postsService.createPost(postCreateRequestDto);
        return new ResponseEntity<>(postDto, HttpStatus.CREATED);
    }

    @GetMapping("/getPosts/{id}")
    public ResponseEntity<PostDto> getPostsById(@PathVariable Long id,HttpServletRequest request){
       // String userIdHeader =  request.getHeader("X-User-Id");
      //  Long userIdHeader=UserContextHolder.getCurrentUserId();
//        log.info("🎯 POSTS-SERVICE X-User-Id: '{}'", userIdHeader);
//
//        if (userIdHeader == null) {
//            log.error("❌ NO X-User-Id from Gateway");
//        }
        PostDto post= postsService.getPostsById(id);
        return ResponseEntity.ok(post);

    }
    @GetMapping("{userId}")
    public ResponseEntity<List<PostDto>> getAllPostsByUser(@PathVariable Long userId){
        List<PostDto> postDtos =postsService.getAllPostsByUser(userId);
        return ResponseEntity.ok(postDtos);
    }
    @GetMapping("/debug")
    public Map<String, Object> debug(HttpServletRequest request) {
        Map<String, Object> debug = new HashMap<>();
        debug.put("xUserId", request.getHeader("X-User-Id"));
        debug.put("allHeaders", Collections.list(request.getHeaderNames()));
        debug.put("path", request.getRequestURI());
        return debug;
    }
}
