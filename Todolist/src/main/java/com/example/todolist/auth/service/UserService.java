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
import java.util.Optional;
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
    public User registerUser(String username, String email, String rawPassword) {
        // Kiểm tra username đã tồn tại chưa
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }

        // Kiểm tra email đã tồn tại chưa
        Optional<User> existingUser = userRepository.findByEmail(email);
        if (existingUser.isPresent()) {
            User user = existingUser.get();

            // Nếu email này thuộc Local account → chặn
            if (user.getAuthProvider() == AuthProvider.LOCAL) {
                throw new RuntimeException("Email already exists (Local account)");
            }

            // Nếu email này thuộc Google/Facebook... → chặn
            throw new RuntimeException(
                    "Email " + email + " đã được đăng nhập bằng " + user.getAuthProvider()
                            + ". Vui lòng dùng phương thức đăng nhập tương ứng."
            );
        }

        // Encode password
        String encodedPassword = passwordEncoder.encode(rawPassword);

        // Tạo user Local
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(encodedPassword);
        user.setAuthProvider(AuthProvider.LOCAL); // ✅ bắt buộc local khi đăng ký

        // Gán role USER_BASIC mặc định
        Role defaultRole = roleRepository.findByName("USER_BASIC")
                .orElseThrow(() -> new RuntimeException("Default role USER_BASIC not found"));

        Set<Role> roles = new HashSet<>();
        roles.add(defaultRole);
        user.setRoles(roles);

        return userRepository.save(user);
    }

    /**
     * Nâng cấp user thành USER_PRO
     */
    public User upgradeToPro(Long userId) {
        Optional<User> optUser = userRepository.findById(userId);
        if (optUser.isEmpty()) {
            throw new RuntimeException("User not found");
        }
        User user = optUser.get();

        Role proRole = roleRepository.findByName("USER_PRO")
                .orElseThrow(() -> new RuntimeException("Role USER_PRO not found"));

        user.getRoles().add(proRole);
        return userRepository.save(user);
    }

    /**
     * Gán role ADMIN cho user
     */
    public User makeAdmin(Long userId) {
        Optional<User> optUser = userRepository.findById(userId);
        if (optUser.isEmpty()) {
            throw new RuntimeException("User not found");
        }
        User user = optUser.get();

        Role adminRole = roleRepository.findByName("ADMIN")
                .orElseThrow(() -> new RuntimeException("Role ADMIN not found"));

        user.getRoles().add(adminRole);
        return userRepository.save(user);
    }
}