package com.example.identity_service.controller;

import com.example.identity_service.dto.request.ApiResponse;
import com.example.identity_service.dto.request.PostRequest;
import com.example.identity_service.dto.response.PostResponse;
import com.example.identity_service.entity.Post;
import com.example.identity_service.service.PostService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/posts")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PostController {
    private PostService postService;

    @GetMapping("/{bookId}")
    public ApiResponse<List<PostResponse>> getAllReviews(@PathVariable String bookId) {
        return ApiResponse.<List<PostResponse>>builder()
                .Result(postService.getAllReviewsByBook(bookId))
                .build();
    }

    @GetMapping("/postDetail/{postId}")
    public ApiResponse<PostResponse> getPost(@PathVariable String postId) {
        return ApiResponse.<PostResponse>builder()
                .Result(postService.getPostById(postId))
                .build();
    }

    @PostMapping("/{bookId}")
    @PreAuthorize("hasAuthority('USER-APPROVEPOST')")
    public ApiResponse<PostResponse> createPost(@PathVariable String bookId, @RequestBody PostRequest request) {
        log.info("Creating new post");
        return ApiResponse.<PostResponse>builder()
                .Result(postService.createPost(bookId, request))
                .build();
    }

    @PutMapping("/{postId}")
    @PreAuthorize("hasAuthority('USER-APPROVEPOST')")
    public ApiResponse<PostResponse> updatePost(@PathVariable String postId, @RequestBody PostRequest request) {
        return ApiResponse.<PostResponse>builder()
                .Result(postService.updatePost(postId, request))
                .build();
    }

    @DeleteMapping("/{postId}")
    @PreAuthorize("hasAuthority('USER-APPROVEPOST') or hasAuthority('MOD_DELETEPOST')")
    public ApiResponse<Void> deletePost(@PathVariable String postId) {
        postService.deletePost(postId);
        return ApiResponse.<Void>builder().build();
    }

    @GetMapping
    public ApiResponse<List<PostResponse>> getAllPosts() {
        return ApiResponse.<List<PostResponse>>builder()
                .Result(postService.getAllPosts())
                .build();
    }

    // API lấy 5 bài viết có nhiều like nhất
    @GetMapping("/top-liked")
    public ApiResponse<List<PostResponse>> getTop5MostLikedPosts() {
        return ApiResponse.<List<PostResponse>>builder()
                .Result(postService.getTop5MostLikedPosts())
                .build();
    }
}
