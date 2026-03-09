package com.rapidrise.task2_jwt_crud_api.service;

import com.rapidrise.task2_jwt_crud_api.dto.*;
import com.rapidrise.task2_jwt_crud_api.entity.InvalidatedToken;
import com.rapidrise.task2_jwt_crud_api.entity.RefreshToken;
import com.rapidrise.task2_jwt_crud_api.entity.User;
import com.rapidrise.task2_jwt_crud_api.exception.*;
import com.rapidrise.task2_jwt_crud_api.jwt.JwtService;
import com.rapidrise.task2_jwt_crud_api.repository.InvalidatedTokenRepository;
import com.rapidrise.task2_jwt_crud_api.repository.RefreshTokenRepository;
import com.rapidrise.task2_jwt_crud_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final InvalidatedTokenRepository invalidatedTokenRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public ResponseEntity<ResponseStructure<String>> register(RegisterRequest request){

        if(!request.getPassword().equals(request.getConfirmPassword()))
            throw new PasswordMismatchException("Passwords do not match");

        if(userRepository.findByUsername(request.getUsername()).isPresent())
            throw new UserAlreadyExistsException("Username already exists");

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        userRepository.save(user);

        ResponseStructure<String> response = new ResponseStructure<>();
        response.setStatus(HttpStatus.CREATED.value());
        response.setMessage("User registered successfully");

        return new ResponseEntity<>(response,HttpStatus.CREATED);
    }


    public ResponseEntity<ResponseStructure<AuthResponse>> login(LoginRequest request){

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid username or password"));

        if(!passwordEncoder.matches(request.getPassword(),user.getPassword()))
            throw new InvalidCredentialsException("Invalid username or password");

        String accessToken = jwtService.generateAccessToken(user.getUsername());

        String refreshTokenValue = UUID.randomUUID().toString();

        RefreshToken token = refreshTokenRepository
                .findByUser(user)
                .orElse(new RefreshToken());

        token.setUser(user);
        token.setToken(refreshTokenValue);
        token.setExpiryDate(Instant.now().plusSeconds(604800));

        refreshTokenRepository.save(token);

        AuthResponse authResponse = new AuthResponse(accessToken,refreshTokenValue);

        ResponseStructure<AuthResponse> response = new ResponseStructure<>();
        response.setStatus(HttpStatus.OK.value());
        response.setMessage("Login successful");
        response.setData(authResponse);

        return new ResponseEntity<>(response,HttpStatus.OK);
    }


    public ResponseEntity<ResponseStructure<AuthResponse>> refreshToken(RefreshRequest request){

        RefreshToken refreshToken = refreshTokenRepository
                .findByToken(request.getRefreshToken())
                .orElseThrow(() -> new InvalidTokenException("Invalid refresh token"));

        if(refreshToken.getExpiryDate().isBefore(Instant.now()))
            throw new TokenExpiredException("Refresh token expired");

        String accessToken =
                jwtService.generateAccessToken(refreshToken.getUser().getUsername());

        AuthResponse authResponse =
                new AuthResponse(accessToken,request.getRefreshToken());

        ResponseStructure<AuthResponse> response = new ResponseStructure<>();
        response.setStatus(HttpStatus.OK.value());
        response.setMessage("Token refreshed");
        response.setData(authResponse);

        return new ResponseEntity<>(response,HttpStatus.OK);
    }


    public ResponseEntity<ResponseStructure<String>> logout(String accessToken,String refreshToken){

        InvalidatedToken invalidatedToken = new InvalidatedToken();
        invalidatedToken.setToken(accessToken);
        invalidatedToken.setExpiryDate(Instant.now().plusSeconds(900));

        invalidatedTokenRepository.save(invalidatedToken);

        refreshTokenRepository.findByToken(refreshToken)
                .ifPresent(refreshTokenRepository::delete);

        ResponseStructure<String> response = new ResponseStructure<>();
        response.setStatus(HttpStatus.OK.value());
        response.setMessage("Logout successful");

        return new ResponseEntity<>(response,HttpStatus.OK);
    }
}
