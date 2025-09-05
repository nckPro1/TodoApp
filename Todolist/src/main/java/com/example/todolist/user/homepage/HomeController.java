package com.example.todolist.user.homepage;

import com.example.todolist.auth.entity.User;
import com.example.todolist.auth.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private final UserRepository userRepository;

    public HomeController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Trang chủ sau khi login
    @GetMapping("/home")
    public String home(Authentication authentication, Model model) {
        if (authentication == null) {
            // chưa login
            model.addAttribute("username", "Guest");
            model.addAttribute("showDisplayNameModal", false);
            return "user/home";
        }

        User user = resolveUser(authentication);

        String displayName = user.getDisplayName();
        boolean showModal = (displayName == null || displayName.isBlank());

        // Hiển thị displayName nếu có, còn không thì fallback về email
        model.addAttribute("username", displayName != null ? displayName : user.getEmail());
        model.addAttribute("showDisplayNameModal", showModal);

        return "user/home"; // trỏ đúng tới templates/user/home.html
    }

    // Submit đặt displayName lần đầu
    @PostMapping("/setup-displayname")
    public String setupDisplayName(@RequestParam String displayName, Authentication authentication) {
        if (authentication == null) {
            return "redirect:/auth/login";
        }

        User user = resolveUser(authentication);
        user.setDisplayName(displayName);
        userRepository.save(user);

        return "redirect:/home";
    }

    /**
     * Lấy User từ Authentication (hỗ trợ cả Local login và Google login).
     */
    private User resolveUser(Authentication authentication) {
        Object principal = authentication.getPrincipal();

        if (principal instanceof OAuth2User oAuth2User) {
            // Google login → tìm theo email
            String email = oAuth2User.getAttribute("email");
            return userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found by email: " + email));
        } else {
            // Local login → Spring Security setName() = email
            String email = authentication.getName();
            return userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found by email: " + email));
        }
    }
}
