package com.example.todolist.auth.controller;

import com.example.todolist.auth.entity.PasswordResetToken;
import com.example.todolist.auth.service.PasswordService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/auth")
public class PasswordController {

    @Autowired
    private PasswordService passwordService;

    @GetMapping("/forgot-password")
    public String forgotPasswordForm() {
        return "auth/forgot-password"; // templates/auth/forgot-password.html
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam("email") String email, Model model) {
        try {
            passwordService.sendPasswordResetEmail(email == null ? null : email.trim().toLowerCase());
            model.addAttribute("message", "Kiểm tra email của bạn để đặt lại mật khẩu!");
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }
        return "auth/forgot-password"; // templates/auth/forgot-password.html
    }

    @GetMapping("/reset-password")
    public String resetPasswordForm(@RequestParam("token") String token, Model model) {
        PasswordResetToken resetToken = passwordService.validatePasswordResetToken(token);
        if (resetToken == null) {
            model.addAttribute("error", "Token không hợp lệ hoặc đã hết hạn!");
            return "auth/reset-password"; // templates/auth/reset-password.html
        }
        model.addAttribute("token", token);
        return "auth/reset-password"; // templates/auth/reset-password.html
    }

    @PostMapping("/reset-password")
    public String processResetPassword(@RequestParam("token") String token,
                                       @RequestParam("newPassword") String newPassword,
                                       @RequestParam("confirmPassword") String confirmPassword,
                                       Model model) {
        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("error", "Mật khẩu xác nhận không khớp!");
            model.addAttribute("token", token);
            return "auth/reset-password"; // templates/auth/reset-password.html
        }

        try {
            passwordService.resetPassword(token, newPassword);
            return "redirect:/auth/login?resetSuccess";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("token", token);
            return "auth/reset-password"; // templates/auth/reset-password.html
        }
    }
}

