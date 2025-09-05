package com.example.todolist.auth.repository;

import com.example.todolist.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Tìm user theo email (dùng cho login + reset password)
    Optional<User> findByEmail(String email);

    // Kiểm tra tồn tại email
    boolean existsByEmail(String email);
}
