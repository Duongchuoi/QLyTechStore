package com.example.identity_service.dto.response;

import com.example.identity_service.entity.Book;
import com.example.identity_service.entity.Comment;
import com.example.identity_service.entity.Post;
import com.example.identity_service.entity.User;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CommentResponse {
    Post post;
    String content;
    User user;
//    List<Like> likes;
    int likeCount;
}
