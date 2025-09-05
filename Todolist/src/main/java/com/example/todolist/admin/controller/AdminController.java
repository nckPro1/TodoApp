package com.example.todolist.admin.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class AdminController {

    @PreAuthorize("hasAuthority('MANAGE_USERS')")
    @GetMapping("/admin/users")
    @ResponseBody
    public String manageUsers() {
        return "Trang quản lý user (Admin only)";
    }
}
