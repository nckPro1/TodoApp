package com.example.todolist.auth.repository;

import com.example.todolist.auth.entity.LoginOtp;
import com.example.todolist.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface LoginOtpRepository extends JpaRepository<LoginOtp, Long> {

    @Modifying
    @Transactional
    void deleteByUserAndUsedFalse(User user);

    Optional<LoginOtp> findByUserAndOtpCodeAndUsedFalse(User user, String otpCode);
}
