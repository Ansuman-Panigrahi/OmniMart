package com.omnimart.auth.service;

import com.omnimart.auth.dto.AuthResponse;
import com.omnimart.auth.dto.LoginRequest;
import com.omnimart.auth.dto.RegisterRequest;
import com.omnimart.auth.entity.User;
import com.omnimart.auth.enums.AuthProvider;
import com.omnimart.auth.enums.UserRoles;
import com.omnimart.auth.repository.RoleRepository;
import com.omnimart.auth.repository.UserRepository;
import com.omnimart.auth.security.JwtService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {

        this.hasValidRole(request.role());

        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new IllegalStateException("An account with this email is already registered. Please log in.");
        }

        var role = roleRepository.findByName(String.valueOf(request.role())).orElseThrow(() ->
                new IllegalStateException("Role not found: " + request.role()));

        User user = new User();
        user.setFullName(request.fullName());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setProvider(AuthProvider.LOCAL);
        user.setRole(role);
        user.setEnabled(true);

        User savedUser = userRepository.save(user);

        String accessToken = jwtService.generateAccessToken(savedUser);

        return new AuthResponse(
                accessToken,
                "Bearer",
                jwtService.getAccessTokenExpirationMs(),
                email,
                request.role()
        );
    }

    public void login(LoginRequest req) {

    }

    private void hasValidRole(UserRoles role) {
        if (role == null) {
            throw new IllegalArgumentException("Role is required!");
        }
        if (role == UserRoles.ADMIN) {
            throw new IllegalArgumentException("Admin accounts are auto generated and can not be publically created!");
        }
        if (!List.of(UserRoles.SELLER, UserRoles.USER).contains(role)) {
            throw new IllegalArgumentException("Invalid role!");
        }
    }
}
