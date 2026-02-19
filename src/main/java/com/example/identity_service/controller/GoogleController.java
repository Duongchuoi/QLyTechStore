package com.example.identity_service.controller;

import com.example.identity_service.dto.response.AuthenticationResponse;
import com.example.identity_service.service.GoogleService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.util.Collections;

@Controller
@RequestMapping("/google")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GoogleController {
    private GoogleService googleService;

    @GetMapping
    ResponseEntity<?> getGoogleLoginUrl() {
        String url = googleService.getGoogleLoginUrl();
        return ResponseEntity.ok(Collections.singletonMap("url", url));
    }

    @GetMapping("/callback")
    public void handleGoogleCallback(@RequestParam("code") String code, HttpServletResponse response) throws IOException {
        AuthenticationResponse jwt = googleService.processGoogleCallback(code);

        // redirect về FE + truyền token
        response.sendRedirect("http://localhost:3000/oauth-success?token=" + jwt.getToken());
    }
}
