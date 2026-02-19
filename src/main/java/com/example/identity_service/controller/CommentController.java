package com.example.identity_service.controller;

import com.example.identity_service.dto.request.ApiResponse;
import com.example.identity_service.dto.request.CommentRequest;
import com.example.identity_service.dto.response.CommentResponse;
import com.example.identity_service.entity.Comment;
import com.example.identity_service.entity.Post;
import com.example.identity_service.service.CommentService;
import com.example.identity_service.service.PostService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/comments")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CommentController {
    private CommentService commentService;

    @PostMapping("/{postId}")
    @PreAuthorize("hasAuthority('USER_APPROVECOMMENT')")
    public ApiResponse<CommentResponse> addComment(@PathVariable String postId, @RequestBody CommentRequest request) {
        return ApiResponse.<CommentResponse>builder()
                .Result(commentService.addComment(postId, request))
                .build();
    }

    @GetMapping("/{postId}")
    public ApiResponse<List<CommentResponse>> getAllComments(@PathVariable String postId) {
        return ApiResponse.<List<CommentResponse>>builder()
                .Result(commentService.getAllCommentsByPost(postId))
                .build();
    }

    @PutMapping("/{commentId}")
    @PreAuthorize("hasAuthority('USER_APPROVECOMMENT')")
    public ApiResponse<CommentResponse> updateComment(@PathVariable String commentId, @RequestBody CommentRequest request) {
        return ApiResponse.<CommentResponse>builder()
                .Result(commentService.updateComment(commentId, request))
                .build();
    }

    @DeleteMapping("/{commentId}")
    @PreAuthorize("hasAuthority('USER_APPROVECOMMENT') or hasAuthority('mod_deletecomment')")
    public ApiResponse<Void> deleteComment(@PathVariable String commentId) {
        commentService.deleteComment(commentId);
        return ApiResponse.<Void>builder().build();
    }
}
