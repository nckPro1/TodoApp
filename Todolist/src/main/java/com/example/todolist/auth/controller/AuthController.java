package com.example.todolist.auth.controller;

import com.example.todolist.auth.entity.User;
import com.example.todolist.auth.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    // Form login
    @GetMapping("/login")
    public String loginPage() {
        return "auth/login"; // trỏ đúng tới templates/auth/login.html
    }

    // Form register
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "auth/register"; // trỏ đúng tới templates/auth/register.html
    }

    // Submit register
    @PostMapping("/register")
    public String registerSubmit(@ModelAttribute("user") User user,
                                 @RequestParam("confirmPassword") String confirmPassword,
                                 Model model) {
        if (!user.getPassword().equals(confirmPassword)) {
            model.addAttribute("error", "Mật khẩu xác nhận không khớp");
            return "auth/register";
        }

        try {
            userService.registerUser(user.getUsername(), user.getEmail(), user.getPassword());
            return "redirect:/auth/login?registerSuccess";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }
    }
}
