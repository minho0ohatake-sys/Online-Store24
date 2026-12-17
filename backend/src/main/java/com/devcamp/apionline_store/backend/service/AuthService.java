package com.devcamp.apionline_store.backend.service;

import com.devcamp.apionline_store.backend.dto.auth.*;
import com.devcamp.apionline_store.backend.entity.Role;
import com.devcamp.apionline_store.backend.entity.Token;
import com.devcamp.apionline_store.backend.entity.User;
import com.devcamp.apionline_store.backend.exception.ApiException;
import com.devcamp.apionline_store.backend.repository.RoleRepository;
import com.devcamp.apionline_store.backend.repository.TokenRepository;
import com.devcamp.apionline_store.backend.repository.UserRepository;
import com.devcamp.apionline_store.backend.security.JwtUtil;
import com.devcamp.apionline_store.backend.security.UserPrincipal;
import com.devcamp.apionline_store.backend.util.PhoneUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final TokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, RoleRepository roleRepository,
                       TokenRepository tokenRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String username = request.username().trim();
        if (userRepository.existsByUsername(username)) {
            throw ApiException.conflict("Tên đăng nhập đã tồn tại");
        }

        String email = blankToNull(request.email());
        if (email != null && userRepository.existsByEmail(email)) {
            throw ApiException.conflict("Email đã được sử dụng");
        }

        String phone = PhoneUtils.normalize(request.phone());
        if (phone != null && !phone.isBlank() && !PhoneUtils.isValid(phone)) {
            throw ApiException.badRequest("Số điện thoại không hợp lệ");
        }

        Role customerRole = roleRepository.findByRoleKey("CUSTOMER")
                .orElseThrow(() -> ApiException.notFound("Chưa cấu hình vai trò CUSTOMER"));

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPhone(blankToNull(phone));
        user.setEnabled(true);
        user.setDeleted(false);
        user.getRoles().add(customerRole);
        userRepository.save(user);

        return toResponse(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsernameAndDeletedFalse(request.username().trim())
                .orElseThrow(() -> ApiException.unauthorized("Tài khoản hoặc mật khẩu không chính xác"));

        if (!Boolean.TRUE.equals(user.getEnabled())) {
            throw ApiException.forbidden("Tài khoản đã bị khóa");
        }
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw ApiException.unauthorized("Tài khoản hoặc mật khẩu không chính xác");
        }

        UserPrincipal principal = new UserPrincipal(user);
        String tokenValue = jwtUtil.generateToken(principal);
        LocalDateTime expiresAt = jwtUtil.getExpiration(tokenValue);

        Token token = new Token();
        token.setUser(user);
        token.setToken(tokenValue);
        token.setTokenExpDate(expiresAt);
        token.setRevoked(false);
        tokenRepository.save(token);

        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        return new AuthResponse(tokenValue, "Bearer", expiresAt, toResponse(user));
    }

    @Transactional
    public void logout(String authorizationHeader) {
        if (authorizationHeader == null) {
            return;
        }
        String token = authorizationHeader.startsWith("Bearer ")
                ? authorizationHeader.substring(7).trim()
                : authorizationHeader.startsWith("Token ")
                ? authorizationHeader.substring(6).trim()
                : authorizationHeader.trim();
        tokenRepository.revokeByToken(token);
    }

    @Transactional(readOnly = true)
    public UserResponse me(String username) {
        User user = userRepository.findByUsernameAndDeletedFalse(username)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy tài khoản"));
        return toResponse(user);
    }

    public UserResponse toResponse(User user) {
        List<String> roles = user.getRoles().stream()
                .map(Role::getRoleKey)
                .sorted()
                .toList();
        return new UserResponse(user.getId(), user.getUsername(), user.getFullName(),
                user.getEmail(), user.getPhone(), Boolean.TRUE.equals(user.getEnabled()), roles);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
