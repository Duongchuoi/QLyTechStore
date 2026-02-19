package com.example.identity_service.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import com.example.identity_service.dto.request.BookRequest;
import com.example.identity_service.entity.Book;
import com.example.identity_service.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.example.identity_service.dto.request.ApiResponse;
import com.example.identity_service.dto.request.UserCreationRequest;
import com.example.identity_service.dto.request.UserUpdateRequest;
import com.example.identity_service.dto.response.UserResponse;
import com.example.identity_service.service.UserService;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserController {
    UserService userService;

    @PostMapping
    ApiResponse<UserResponse> createUser(@RequestBody @Valid UserCreationRequest request) {
        return ApiResponse.<UserResponse>builder()
                .Result(userService.createUser(request))
                .build();
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    ApiResponse<List<UserResponse>> getUsers(HttpServletRequest httpServletRequest) {
        return ApiResponse.<List<UserResponse>>builder()
                .Result(userService.getUsers())
                .build();
    }

    @GetMapping("/{userId}")
    @PostAuthorize("returnObject.username == authentication.name")
    ApiResponse<UserResponse> getUser(@PathVariable("userId") String userId) {
        return ApiResponse.<UserResponse>builder()
                .Result(userService.getUser(userId))
                .build();
    }

    @GetMapping("/myInfo")
    ApiResponse<UserResponse> getMyInfo() {
        return ApiResponse.<UserResponse>builder()
                .Result(userService.getMyInfo())
                .build();
    }

    @PutMapping("/{userId}")
    ApiResponse<UserResponse> updateUser(@PathVariable String userId, @RequestBody UserUpdateRequest request) {
        return ApiResponse.<UserResponse>builder()
                .Result(userService.updateUser(userId, request))
                .build();
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    ApiResponse<String> deleteUser(@PathVariable String userId) {
        userService.deleteUser(userId);
        return ApiResponse.<String>builder().Result("User has been deleted").build();
    }

    @GetMapping("/me")
    ResponseEntity<User> getCurrentUser() {
        // Delegate the logic to the UserService
        return ResponseEntity.ok(userService.getCurrentUser());
    }


    @PostMapping("/{userId}/revoke-permission")
    @PreAuthorize("hasRole('ADMIN')")
    ApiResponse<String> revokePermission(@PathVariable String userId, @RequestBody Map<String, String> requestBody) {
        String permissionName = requestBody.get("permissionName");
        userService.revokePermission(userId, permissionName);
        return ApiResponse.<String>builder()
                .Result("Permission revoked successfully")
                .build();
    }

    @PostMapping("/{userId}/restore-permission")
    @PreAuthorize("hasRole('ADMIN')")
    ApiResponse<String> restorePermission(@PathVariable String userId, @RequestBody Map<String, String> requestBody) {
        String permissionName = requestBody.get("permissionName");
        userService.restorePermission(userId, permissionName);
        return ApiResponse.<String>builder()
                .Result("Permission restored successfully")
                .build();
    }

    @PostMapping(value = "/createad")
    @PreAuthorize("hasRole('ADMIN')")
    ApiResponse<User> saveAdUser(@ModelAttribute @Valid UserCreationRequest request) throws IOException {
        return ApiResponse.<User>builder()
                .Result(userService.saveAdUser(request))
                .build();
    }

    @GetMapping("/export/excel")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> exportUsersToExcel() {
        byte[] excelData = userService.exportUsersToExcel();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=users.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(excelData);
    }
}
