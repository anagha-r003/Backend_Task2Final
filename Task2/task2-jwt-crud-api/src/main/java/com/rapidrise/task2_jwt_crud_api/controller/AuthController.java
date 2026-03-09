package com.rapidrise.task2_jwt_crud_api.controller;

import com.rapidrise.task2_jwt_crud_api.dto.LoginRequest;
import com.rapidrise.task2_jwt_crud_api.dto.LogoutRequest;
import com.rapidrise.task2_jwt_crud_api.dto.RefreshRequest;
import com.rapidrise.task2_jwt_crud_api.dto.RegisterRequest;
import com.rapidrise.task2_jwt_crud_api.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request){
        return authService.register(request);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request){
        return authService.login(request);
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody RefreshRequest request){
        return authService.refreshToken(request);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody LogoutRequest request){

        String accessToken = authHeader.substring(7);

        return authService.logout(accessToken, request.getRefreshToken());
    }
}
