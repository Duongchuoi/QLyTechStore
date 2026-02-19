package com.example.identity_service.mapper;

import com.example.identity_service.dto.request.CommentRequest;
import com.example.identity_service.dto.request.PostRequest;
import com.example.identity_service.dto.response.CommentResponse;
import com.example.identity_service.dto.response.PostResponse;
import com.example.identity_service.entity.Comment;
import com.example.identity_service.entity.Post;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CommentMapper {
    @Mapping(target = "post", ignore = true)
    @Mapping(target = "user", ignore = true)
    Comment toComment(CommentRequest request);

    CommentResponse toCommentResponse(Comment comment);

    void updateComment(@MappingTarget Comment comment, CommentRequest request);
}
