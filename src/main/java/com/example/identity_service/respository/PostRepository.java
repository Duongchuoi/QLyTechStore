package com.example.identity_service.respository;

import com.example.identity_service.entity.Post;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, String> {
    @Query("SELECT p FROM Post p JOIN FETCH p.book JOIN FETCH p.user WHERE p.book.id = :bookId")
    List<Post> findByBookId(String bookId);

    @Query("SELECT p FROM Post p JOIN FETCH p.book JOIN FETCH p.user WHERE p.id = :postId")
    Optional<Post> findByIdWithJoin(@Param("postId") String postId);

    @Query("SELECT p FROM Post p JOIN FETCH p.book JOIN FETCH p.user")
    List<Post> findAllWithJoin();

    List<Post> findTop5ByOrderByLikeCountDesc();
}
