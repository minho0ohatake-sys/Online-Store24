package com.devcamp.apionline_store.backend.config;

import com.devcamp.apionline_store.backend.entity.Role;
import com.devcamp.apionline_store.backend.entity.User;
import com.devcamp.apionline_store.backend.repository.RoleRepository;
import com.devcamp.apionline_store.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(RoleRepository roleRepository, UserRepository userRepository,
                      PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Role adminRole = roleRepository.findByRoleKey("ADMIN")
                .orElseGet(() -> createRole("ADMIN", "Quản trị viên", "Toàn quyền quản lý cửa hàng"));
        roleRepository.findByRoleKey("CUSTOMER")
                .orElseGet(() -> createRole("CUSTOMER", "Khách hàng", "Mua hàng và đánh giá sản phẩm"));

        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("Admin@123"));
            admin.setFullName("Nguyễn Quản Trị");
            admin.setEmail("admin@store24.vn");
            admin.setPhone("0900000001");
            admin.setEnabled(true);
            admin.setDeleted(false);
            admin.getRoles().add(adminRole);
            userRepository.save(admin);
            log.info("Đã tạo tài khoản admin mặc định: admin / Admin@123");
        }
    }

    private Role createRole(String key, String name, String description) {
        Role role = new Role();
        role.setRoleKey(key);
        role.setRoleName(name);
        role.setDescription(description);
        return roleRepository.save(role);
    }
}
