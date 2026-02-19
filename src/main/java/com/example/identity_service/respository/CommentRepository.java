package com.example.identity_service.respository;

import com.example.identity_service.entity.Comment;
import com.example.identity_service.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CommentRepository extends JpaRepository<Comment, String> {
    @Query("SELECT c FROM Comment c JOIN FETCH c.post JOIN FETCH c.user WHERE c.post.id = :postId")
    List<Comment> findByPostId(String postId);

    @Query("SELECT c FROM Comment c JOIN FETCH c.post JOIN FETCH c.user WHERE c.id = :commentId")
    Optional<Comment> findByIdWithJoin(@Param("commentId") String commentId);
}
