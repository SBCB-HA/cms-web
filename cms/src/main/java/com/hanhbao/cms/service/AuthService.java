package com.hanhbao.cms.service;

import com.hanhbao.cms.dto.*;
import com.hanhbao.cms.entity.Role;
import com.hanhbao.cms.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.hanhbao.cms.repository.RoleRepository;
import com.hanhbao.cms.repository.UserRepository;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;


    public UserResponse register(RegisterRequest req) {
        if (userRepository.existsByUserEmail(req.getUserEmail()))
            throw AppException.conflict("Email already in use");
        if (userRepository.existsByUserPhone(req.getUserPhone()))
            throw AppException.conflict("Phone already in use");

        Role userRole = roleRepository.findByRoleName("USER")
                .orElseThrow(() -> AppException.notFound("Role USER not found"));

        User user = User.builder()
                .userName(req.getUserName())
                .userEmail(req.getUserEmail())
                .userPhone(req.getUserPhone())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .roles(Set.of(userRole))
                .build();

        userRepository.save(user);
        return mapToUserResponse(user);
    }

    public AuthResponse login(LoginRequest req) {
        var auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword())
        );

        var principal = (UserPrincipal) auth.getPrincipal();
        String accessToken = jwtUtil.generateAccessToken(principal.getEmail());
        String refreshToken = jwtUtil.generateRefreshToken(principal.getEmail());
        var user = userRepository.findByUserEmail(req.getEmail())
                .orElseThrow(() -> AppException.notFound("User not found"));

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .user(mapToUserResponse(user))
                .build();
    }

    public AuthResponse refreshToken(String refreshToken) {
        if (!jwtUtil.isTokenValid(refreshToken))
            throw AppException.badRequest("Invalid refresh token");

        String email = jwtUtil.extractUserId(refreshToken);
        String newAccessToken = jwtUtil.generateAccessToken(email);
        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshToken)
                .build();
    }

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .userId(user.getUserId())
                .userName(user.getUserName())
                .userEmail(user.getUserEmail())
                .userPhone(user.getUserPhone())
                .isActive(user.getIsActive())
                .roles(user.getRoles().stream()
                        .map(Role::getRoleName)
                        .collect(Collectors.toSet()))
                .createdAt(user.getCreatedAt())
                .build();
    }
}