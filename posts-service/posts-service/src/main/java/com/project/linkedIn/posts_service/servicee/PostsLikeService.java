package com.project.linkedIn.posts_service.servicee;

import com.project.linkedIn.posts_service.auth.UserContextHolder;
import com.project.linkedIn.posts_service.entity.Post;
import com.project.linkedIn.posts_service.entity.PostLike;
import com.project.linkedIn.posts_service.event.PostLikedEvent;
import com.project.linkedIn.posts_service.exception.BadRequestException;
import com.project.linkedIn.posts_service.exception.ResourceNotFoundException;
import com.project.linkedIn.posts_service.repository.PostsLikeRepository;
import com.project.linkedIn.posts_service.repository.PostsRepository;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PostsLikeService {

    private final PostsRepository postsRepository;
    private final PostsLikeRepository postsLikeRepository;
    private final KafkaTemplate<Long,PostLikedEvent> kafkaTemplate;

    public void likingThePost(Long postId) {
        Long userId= UserContextHolder.getCurrentUserId();

        Post post =postsRepository.findById(postId).orElseThrow(()-> new ResourceNotFoundException("post not found with id"+postId));

        boolean alreadyLiked=postsLikeRepository.existsByUserIdAndPostId(userId,postId);
        if(alreadyLiked){
            throw new BadRequestException("cannot like it again");
        }
        PostLike postLike=new PostLike();
        postLike.setPostId(postId);
        postLike.setUserId(userId);
        postsLikeRepository.save(postLike);

        PostLikedEvent postLikedEvent=
                PostLikedEvent.builder().likedByUserId(userId).postId(postLike.getPostId()).creatorId(post.getId()).build();

        kafkaTemplate.send("post-liked-topic",postId,postLikedEvent);

    }

    public void UnlikingThePost(Long postId, long l) {
        boolean existsById=postsRepository.existsById(postId);
        if(!existsById){
            throw new ResourceNotFoundException("post not found with id"+postId);
        }
        boolean alreadyLiked=postsLikeRepository.existsByUserIdAndPostId(l,postId);
        if(!alreadyLiked){
            throw new BadRequestException("cannot unlike it if not liked");
        }
        postsLikeRepository.deleteByUserIdAndPostId(l,postId);
    }
}
