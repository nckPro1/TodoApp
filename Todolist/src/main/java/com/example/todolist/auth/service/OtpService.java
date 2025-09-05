package com.example.todolist.auth.service;

import com.example.todolist.auth.entity.LoginOtp;
import com.example.todolist.auth.entity.User;
import com.example.todolist.auth.repository.LoginOtpRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class OtpService {

    @Autowired
    private LoginOtpRepository otpRepo;

    @Autowired
    private JavaMailSender mailSender;

    // Sinh OTP random 6 số
    public String generateOtp() {
        Random random = new Random();
        int otp = 100000 + random.nextInt(900000);
        return String.valueOf(otp);
    }

    // Gửi OTP (xóa OTP cũ trước khi tạo mới)
    public void sendOtp(User user) {
        // ❌ Xóa OTP cũ chưa dùng
        otpRepo.deleteByUserAndUsedFalse(user);

        // ✅ Tạo OTP mới
        String otpCode = generateOtp();

        LoginOtp otp = new LoginOtp();
        otp.setUser(user);
        otp.setOtpCode(otpCode);
        otp.setExpiryTime(LocalDateTime.now().plusMinutes(5));
        otp.setUsed(false);
        otpRepo.save(otp);

        // Soạn email
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("Mã OTP đăng nhập - TodoList");
        message.setText("Xin chào " + (user.getDisplayName() != null ? user.getDisplayName() : user.getEmail()) +
                ",\n\nMã OTP của bạn là: " + otpCode +
                "\nMã này sẽ hết hạn sau 5 phút.\n\n" +
                "Nếu bạn không yêu cầu, hãy bỏ qua email này.");

        mailSender.send(message);
    }

    // Xác thực OTP
    public boolean verifyOtp(User user, String otpCode) {
        Optional<LoginOtp> optionalOtp = otpRepo.findByUserAndOtpCodeAndUsedFalse(user, otpCode);
        if (optionalOtp.isEmpty()) {
            return false;
        }

        LoginOtp otp = optionalOtp.get();
        if (otp.getExpiryTime().isBefore(LocalDateTime.now())) {
            otpRepo.delete(otp); // Xóa OTP hết hạn
            return false;
        }

        otp.setUsed(true);
        otpRepo.save(otp);
        return true;
    }
}

