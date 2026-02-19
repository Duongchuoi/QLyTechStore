package com.example.identity_service.mapper;

import com.example.identity_service.dto.request.PostRequest;
import com.example.identity_service.dto.request.UserCreationRequest;
import com.example.identity_service.dto.request.UserUpdateRequest;
import com.example.identity_service.dto.response.PermissionResponse;
import com.example.identity_service.dto.response.PostResponse;
import com.example.identity_service.dto.response.RoleResponse;
import com.example.identity_service.dto.response.UserResponse;
import com.example.identity_service.entity.Permission;
import com.example.identity_service.entity.Post;
import com.example.identity_service.entity.Role;
import com.example.identity_service.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface PostMapper {
    @Mapping(target = "book", ignore = true)
    @Mapping(target = "user", ignore = true)
    Post toPost(PostRequest request);

    PostResponse toPostResponse(Post Post);

    void updatePost(@MappingTarget Post post, PostRequest request);
}
