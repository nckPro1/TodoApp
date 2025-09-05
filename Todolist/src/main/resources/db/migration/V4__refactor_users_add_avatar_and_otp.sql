-- V4__refactor_users_add_avatar_and_otp.sql

-- 1. Xóa cột username (login giờ chỉ dùng email)
ALTER TABLE users
DROP COLUMN username;

-- 2. Thêm avatar_url cho user
ALTER TABLE users
    ADD COLUMN avatar_url VARCHAR(255) NULL AFTER display_name;

-- 3. Đảm bảo email là unique (nếu chưa có constraint thì thêm)
ALTER TABLE users
    MODIFY COLUMN email VARCHAR(100) NOT NULL UNIQUE;

-- 4. Tạo bảng login_otps cho OTP login
CREATE TABLE login_otps (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            user_id BIGINT NOT NULL,
                            otp_code VARCHAR(6) NOT NULL,
                            expiry_time TIMESTAMP NOT NULL,
                            is_used BOOLEAN DEFAULT FALSE,
                            FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 5. Index để tối ưu query OTP
CREATE INDEX idx_login_otps_user_id ON login_otps(user_id);
CREATE INDEX idx_login_otps_expiry_time ON login_otps(expiry_time);
