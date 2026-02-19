package com.example.identity_service.service;

import com.example.identity_service.dto.request.CommentRequest;
import com.example.identity_service.dto.response.CommentResponse;
import com.example.identity_service.entity.Comment;
import com.example.identity_service.entity.Post;
import com.example.identity_service.entity.User;
import com.example.identity_service.exception.AppException;
import com.example.identity_service.exception.ErrorCode;
import com.example.identity_service.mapper.CommentMapper;
import com.example.identity_service.respository.CommentRepository;
import com.example.identity_service.respository.PostRepository;
import com.example.identity_service.respository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CommentService {
    PostRepository postRepository;
    CommentRepository commentRepository;
    UserRepository userRepository;
    CommentMapper commentMapper;



    public CommentResponse addComment(String postId, CommentRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        // Lấy user từ token
        User user = userRepository.findByUsernameWithRoles(username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        // Lấy post từ ID
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new AppException(ErrorCode.POST_NOT_FOUND));
        try {
            // Thiết lập thông tin comment
            Comment comment = commentMapper.toComment(request);
            comment.setPost(post);
            comment.setUser(user);
            comment = commentRepository.save(comment);
            return commentMapper.toCommentResponse(comment);
        } catch (DataIntegrityViolationException e) {
            throw new AppException(ErrorCode.COMMENT_SAVE_FAILED);
        }
    }

    public List<CommentResponse> getAllCommentsByPost(String postId) {
        if (!postRepository.existsById(postId)) {
            throw new AppException(ErrorCode.POST_NOT_FOUND);
        }
        return commentRepository.findByPostId(postId).stream()
                .map(commentMapper::toCommentResponse).toList();
    }


    public CommentResponse updateComment(String commentId, CommentRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Comment comment = commentRepository.findByIdWithJoin(commentId)
                .orElseThrow(() -> new AppException(ErrorCode.COMMENT_NOT_FOUND));

        // Chỉ cho phép người đăng bình luận chỉnh sửa
        if (!comment.getUser().getUsername().equals(username)) {
            throw new AppException(ErrorCode.UNAUTHORIZED_ACTION);
        }

        try {
            comment.setContent(request.getContent());
            comment = commentRepository.save(comment);
            return commentMapper.toCommentResponse(comment);
        } catch (DataIntegrityViolationException e) {
            throw new AppException(ErrorCode.COMMENT_UPDATE_FAILED);
        }
    }


    public void deleteComment(String commentId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Comment comment = commentRepository.findByIdWithJoin(commentId)
                .orElseThrow(() -> new AppException(ErrorCode.COMMENT_NOT_FOUND));

        // Chỉ cho phép người đăng hoặc mod xóa bình luận
        if (!comment.getUser().getUsername().equals(username) &&
                !SecurityContextHolder.getContext().getAuthentication().getAuthorities()
                        .contains(new SimpleGrantedAuthority("mod_deletecomment"))) {
            throw new AppException(ErrorCode.UNAUTHORIZED_ACTION);
        }

        try {
            comment.setDeleted(true);
            commentRepository.save(comment);
        } catch (Exception e) {
            throw new AppException(ErrorCode.COMMENT_DELETION_FAILED);
        }
    }

}
