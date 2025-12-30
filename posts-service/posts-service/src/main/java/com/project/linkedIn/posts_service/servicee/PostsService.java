package com.project.linkedIn.posts_service.servicee;


import com.project.linkedIn.posts_service.auth.UserContextHolder;
import com.project.linkedIn.posts_service.clients.ConnectionClient;
import com.project.linkedIn.posts_service.dto.PersonDto;
import com.project.linkedIn.posts_service.dto.PostCreateRequestDto;
import com.project.linkedIn.posts_service.dto.PostDto;
import com.project.linkedIn.posts_service.entity.Post;
import com.project.linkedIn.posts_service.event.PostCreatedEvent;
import com.project.linkedIn.posts_service.exception.ResourceNotFoundException;
import com.project.linkedIn.posts_service.repository.PostsRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostsService {

    private final PostsRepository postsRepository;

    private final ModelMapper modelMapper;

    private final ConnectionClient connectionClient;

    private final KafkaTemplate<Long, PostCreatedEvent> kafkaTemplate;



    public PostDto createPost(PostCreateRequestDto postCreateRequestDto) {
        Long userId=UserContextHolder.getCurrentUserId();
        Post post=modelMapper.map(postCreateRequestDto,Post.class);
        post.setUserId(userId);
        Post post1= postsRepository.save(post);
        PostCreatedEvent postCreatedEvent=
                PostCreatedEvent.builder().postId(post1.getId()).creatorId(userId).content(post1.getContent()).build();

        kafkaTemplate.send("post-created-topic",postCreatedEvent);
       return modelMapper.map(post1,PostDto.class);
    }

    public PostDto getPostsById(Long id) {
//        Long userIdHeader= UserContextHolder.getCurrentUserId();
//       List<PersonDto> firstConnection= connectionClient.getFirstDegree();
//        // Simple logging
//        System.out.println("=== DEBUG ===");
//        System.out.println("User ID: " + userIdHeader);
//        System.out.println("First connections count: " + firstConnection.size());
//        firstConnection.forEach(p ->
//                System.out.println("  - " + p.getUserId() + ": " + p.getName())
//        );
//        System.out.println("=== END DEBUG ===");

       Post post= postsRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("post not found with postId"+id));
        return modelMapper.map(post,PostDto.class);

    }

    public List<PostDto> getAllPostsByUser(Long userId){
        List<Post> posts =postsRepository.findByUserId(userId);
        return posts.stream().map((element)->modelMapper.map(element,PostDto.class)).collect(Collectors.toList());


    }
}
