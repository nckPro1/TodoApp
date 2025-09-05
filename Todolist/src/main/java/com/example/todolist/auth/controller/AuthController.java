package com.example.todolist.auth.controller;

import com.example.todolist.auth.entity.User;
import com.example.todolist.auth.repository.UserRepository;
import com.example.todolist.auth.service.OtpService;
import com.example.todolist.auth.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private OtpService otpService;

    // === Hiển thị form login ===
    @GetMapping("/login")
    public String loginForm() {
        return "auth/login"; // templates/auth/login.html
    }

    // === Xử lý login (bước 1: email/password) ===
    @PostMapping("/login")
    public String processLogin(@RequestParam String email,
                               @RequestParam String password,
                               Model model) {
        try {
            // Xác thực email/password (nếu sai sẽ ném AuthenticationException)
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password)
            );

            // Nếu đúng → tìm user
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));

            // Gửi OTP tới email user
            otpService.sendOtp(user);

            // Chuyển sang bước verify OTP
            return "redirect:/otp/verify?email=" + email;

        } catch (AuthenticationException e) {
            model.addAttribute("error", "Email hoặc mật khẩu không đúng!");
            return "auth/login";
        }
    }

    // === Hiển thị form đăng ký ===
    @GetMapping("/register")
    public String registerForm() {
        return "auth/register"; // templates/auth/register.html
    }

    // === Xử lý đăng ký ===
    @PostMapping("/register")
    public String processRegister(@RequestParam String email,
                                  @RequestParam String password,
                                  @RequestParam String displayName,
                                  Model model) {
        try {
            // Ở đây bạn có thể truyền role mặc định (ví dụ "USER")
            userService.registerUser(email, password, displayName, null);
            return "redirect:/auth/login?registered";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }
    }
}
