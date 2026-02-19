package com.example.identity_service.service;

import com.example.identity_service.dto.request.PostRequest;
import com.example.identity_service.dto.response.PostResponse;
import com.example.identity_service.entity.Book;
import com.example.identity_service.entity.Post;
import com.example.identity_service.entity.User;
import com.example.identity_service.exception.AppException;
import com.example.identity_service.exception.ErrorCode;
import com.example.identity_service.mapper.PostMapper;
import com.example.identity_service.respository.BookRepository;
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
public class PostService {
    PostRepository postRepository;
    BookRepository bookRepository;
    UserRepository userRepository;
    PostMapper postMapper;

    public List<PostResponse> getAllReviewsByBook(String bookId) {
        try {
            return postRepository.findByBookId(bookId).stream()
                    .map(postMapper::toPostResponse)
                    .toList();
        } catch (Exception e) {
            throw new AppException(ErrorCode.POST_RETRIEVAL_FAILED);
        }
    }

    public PostResponse getPostById(String postId) {
        return postMapper.toPostResponse(
                postRepository.findByIdWithJoin(postId)
                .orElseThrow(() -> new AppException(ErrorCode.POST_NOT_FOUND)));
    }


    public PostResponse createPost(String bookId, PostRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsernameWithRoles(username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new AppException(ErrorCode.BOOK_NOT_FOUND));

        try {
            Post post = postMapper.toPost(request);
            post.setBook(book);
            post.setUser(user);
            post = postRepository.save(post);
            return postMapper.toPostResponse(post);
        } catch (DataIntegrityViolationException e) {
            throw new AppException(ErrorCode.POST_CREATION_FAILED);
        }
    }


    public PostResponse updatePost(String postId, PostRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Post post = postRepository.findByIdWithJoin(postId)
                .orElseThrow(() -> new AppException(ErrorCode.POST_NOT_FOUND));

        // Chỉ cho phép người đăng bài mới có thể chỉnh sửa
        if (!post.getUser().getUsername().equals(username)) {
            throw new AppException(ErrorCode.UNAUTHORIZED_ACTION);
        }

        try {
            post.setTitle(request.getTitle());
            post.setContent(request.getContent());
            post = postRepository.save(post);
            return postMapper.toPostResponse(post);
        } catch (DataIntegrityViolationException e) {
            throw new AppException(ErrorCode.POST_UPDATE_FAILED);
        }
    }


    public void deletePost(String postId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Post post = postRepository.findByIdWithJoin(postId)
                .orElseThrow(() -> new AppException(ErrorCode.POST_NOT_FOUND));

        // Chỉ cho phép người đăng hoặc người có quyền xóa
        if (!post.getUser().getUsername().equals(username) &&
                !SecurityContextHolder.getContext().getAuthentication().getAuthorities()
                        .contains(new SimpleGrantedAuthority("MOD_DELETEPOST"))) {
            throw new AppException(ErrorCode.UNAUTHORIZED_ACTION);
        }

        try {
            post.setDeleted(true);
            postRepository.save(post);
        } catch (Exception e) {
            throw new AppException(ErrorCode.POST_DELETION_FAILED);
        }
    }

    public List<PostResponse> getAllPosts() {
        try {
            return postRepository.findAllWithJoin().stream()
                    .map(postMapper::toPostResponse)
                    .toList();
        } catch (Exception e) {
            throw new AppException(ErrorCode.POST_RETRIEVAL_FAILED);
        }
    }

    public List<PostResponse> getTop5MostLikedPosts() {
        try {
            return postRepository.findTop5ByOrderByLikeCountDesc().stream()
                    .map(postMapper::toPostResponse)
                    .toList();
        } catch (Exception e) {
            throw new AppException(ErrorCode.POST_RETRIEVAL_FAILED);
        }
    }
}
