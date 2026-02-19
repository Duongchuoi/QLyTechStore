package com.example.identity_service.dto.response;

import com.example.identity_service.entity.Book;
import com.example.identity_service.entity.Comment;
import com.example.identity_service.entity.Like;
import com.example.identity_service.entity.User;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PostResponse {
    String id;
    Book book;
    String title;
    String content;
    User user;
    List<Comment> comments;
//    List<Like> likes;
    int likeCount;
}
