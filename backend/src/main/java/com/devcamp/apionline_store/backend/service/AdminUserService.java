package com.devcamp.apionline_store.backend.service;

import com.devcamp.apionline_store.backend.dto.admin.UserAdminResponse;
import com.devcamp.apionline_store.backend.dto.admin.UserUpdateRequest;
import com.devcamp.apionline_store.backend.dto.common.PageResponse;
import com.devcamp.apionline_store.backend.entity.Role;
import com.devcamp.apionline_store.backend.entity.User;
import com.devcamp.apionline_store.backend.exception.ApiException;
import com.devcamp.apionline_store.backend.repository.RoleRepository;
import com.devcamp.apionline_store.backend.repository.UserRepository;
import com.devcamp.apionline_store.backend.security.UserPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class AdminUserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public AdminUserService(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<UserAdminResponse> search(String search, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<User> users = userRepository.searchAdmin(search == null || search.isBlank() ? null : search.trim(),
                pageable);
        return PageResponse.of(users.map(this::toResponse));
    }

    @Transactional
    public UserAdminResponse update(Long id, UserUpdateRequest request, UserPrincipal principal) {
        User user = userRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy tài khoản"));

        if (id.equals(principal.getId()) && !Boolean.TRUE.equals(request.enabled())) {
            throw ApiException.badRequest("Không thể tự khóa tài khoản của mình");
        }

        Set<Role> roles = new HashSet<>(user.getRoles());
        if (request.roles() != null) {
            roles.clear();
            for (String roleKey : request.roles()) {
                Role role = roleRepository.findByRoleKey(roleKey)
                        .orElseThrow(() -> ApiException.badRequest("Vai trò không tồn tại: " + roleKey));
                roles.add(role);
            }
            if (id.equals(principal.getId()) && roles.stream().noneMatch(r -> "ADMIN".equals(r.getRoleKey()))) {
                throw ApiException.badRequest("Không thể tự bỏ quyền ADMIN của mình");
            }
        }

        user.setEnabled(request.enabled());
        user.getRoles().clear();
        user.getRoles().addAll(roles);
        userRepository.save(user);
        return toResponse(user);
    }

    private UserAdminResponse toResponse(User user) {
        List<String> roles = user.getRoles().stream().map(Role::getRoleKey).sorted().toList();
        return new UserAdminResponse(user.getId(), user.getUsername(), user.getFullName(), user.getEmail(),
                user.getPhone(), Boolean.TRUE.equals(user.getEnabled()), roles, user.getLastLoginAt(),
                user.getCreatedAt());
    }
}
