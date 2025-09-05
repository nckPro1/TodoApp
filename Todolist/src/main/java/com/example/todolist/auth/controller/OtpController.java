package com.example.todolist.auth.controller;

import com.example.todolist.auth.entity.User;
import com.example.todolist.auth.repository.UserRepository;
import com.example.todolist.auth.service.OtpService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/otp")
public class OtpController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OtpService otpService;

    // Trang nhập OTP
    @GetMapping("/verify")
    public String verifyOtpPage(@RequestParam String email, Model model) {
        model.addAttribute("email", email == null ? null : email.trim().toLowerCase());
        return "auth/verify-otp";
    }

    // Xử lý nhập OTP
    @PostMapping("/verify")
    public String verifyOtp(@RequestParam String email,
                            @RequestParam String otpCode,
                            HttpServletRequest request,
                            Model model) {
        email = email == null ? null : email.trim().toLowerCase();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));

        boolean valid = otpService.verifyOtp(user, otpCode);
        if (!valid) {
            model.addAttribute("error", "Mã OTP không hợp lệ hoặc đã hết hạn");
            model.addAttribute("email", email);
            return "auth/verify-otp";
        }

        // ✅ Nếu OTP hợp lệ → set Authentication
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                user.getEmail(),
                null,
                user.getRoles().stream()
                        .map(r -> new SimpleGrantedAuthority("ROLE_" + r.getName()))
                        .toList()
        );

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        // Lưu SecurityContext vào session
        HttpSession session = request.getSession(true);
        session.setAttribute("SPRING_SECURITY_CONTEXT", context);

        return "redirect:/home";
    }

    // Resend OTP
    @PostMapping("/resend")
    public String resendOtp(@RequestParam String email, Model model) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));

        otpService.sendOtp(user);

        model.addAttribute("email", email);
        model.addAttribute("message", "Đã gửi lại OTP tới email " + email);
        return "auth/verify-otp";
    }
}
