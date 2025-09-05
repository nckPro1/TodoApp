package com.example.todolist.auth.service;

import com.example.todolist.auth.entity.AuthProvider;
import com.example.todolist.auth.entity.Role;
import com.example.todolist.auth.entity.User;
import com.example.todolist.auth.repository.RoleRepository;
import com.example.todolist.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Đăng ký user mới (mặc định gán role USER_BASIC)
     */
    public User registerUser(String email, String rawPassword, String displayName, String avatar) {
        // Chuẩn hoá email
        email = email == null ? null : email.trim().toLowerCase();
        // Kiểm tra email đã tồn tại chưa
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        // Encode password
        String encodedPassword = passwordEncoder.encode(rawPassword);

        // Tạo user Local
        User user = new User();
        user.setEmail(email);
        user.setPassword(encodedPassword);
        user.setAuthProvider(AuthProvider.LOCAL);
        user.setDisplayName(displayName);
        user.setAvatar(avatar); // có thể null hoặc ảnh default

        // Gán role USER_BASIC mặc định
        Role defaultRole = roleRepository.findByName("USER_BASIC")
                .orElseThrow(() -> new RuntimeException("Default role USER_BASIC not found"));

        Set<Role> roles = new HashSet<>();
        roles.add(defaultRole);
        user.setRoles(roles);

        return userRepository.save(user);
    }

    // Các hàm upgradeToPro và makeAdmin giữ nguyên
}
