package com.example.todolist.auth.service;

import com.example.todolist.auth.entity.AuthProvider;
import com.example.todolist.auth.entity.Role;
import com.example.todolist.auth.entity.User;
import com.example.todolist.auth.repository.RoleRepository;
import com.example.todolist.auth.repository.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public CustomOAuth2UserService(UserRepository userRepository,
                                   RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest)
            throws OAuth2AuthenticationException {
        OAuth2User oauthUser = super.loadUser(userRequest);

        String email = oauthUser.getAttribute("email");
        if (email == null) {
            throw new OAuth2AuthenticationException("Không lấy được email từ Google");
        }

        Optional<User> existingUser = userRepository.findByEmail(email);

        if (existingUser.isPresent()) {
            User user = existingUser.get();

            // ❌ Nếu user là LOCAL → chặn login bằng Google
            if (user.getAuthProvider() == AuthProvider.LOCAL) {
                throw new OAuth2AuthenticationException(
                        "Email " + email + " đã được đăng ký bằng tài khoản Local. " +
                                "Vui lòng đăng nhập bằng email/password."
                );
            }

            // Nếu user đã là GOOGLE → cho phép login bình thường
            return buildOAuth2User(oauthUser, user);
        }

        // Nếu chưa có user trong DB → tạo mới
        User newUser = new User();
        newUser.setEmail(email);
        newUser.setPassword("");      // OAuth2 user không có password local
        newUser.setAuthProvider(AuthProvider.GOOGLE);

        // Dùng tên hiển thị từ Google (name) nếu có
        String name = oauthUser.getAttribute("name");
        if (name != null) {
            newUser.setDisplayName(name);
        }

        // Nếu có ảnh đại diện từ Google → set avatar
        String picture = oauthUser.getAttribute("picture");
        if (picture != null) {
            newUser.setAvatar(picture);
        }

        Role defaultRole = roleRepository.findByName("USER_BASIC")
                .orElseThrow(() -> new RuntimeException("Role USER_BASIC chưa tồn tại trong DB"));
        newUser.getRoles().add(defaultRole);

        User savedUser = userRepository.save(newUser);

        return buildOAuth2User(oauthUser, savedUser);
    }

    private OAuth2User buildOAuth2User(OAuth2User oauthUser, User user) {
        List<GrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName()))
                .collect(Collectors.toList());

        return new DefaultOAuth2User(
                authorities,
                oauthUser.getAttributes(),
                "email" // key chính để xác định danh tính
        );
    }
}
