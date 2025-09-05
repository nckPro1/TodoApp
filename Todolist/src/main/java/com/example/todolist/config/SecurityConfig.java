package com.example.todolist.config;

import com.example.todolist.auth.service.CustomOAuth2UserService;
import com.example.todolist.auth.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@EnableMethodSecurity  // Cho phép dùng @PreAuthorize trong controller
@Configuration
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final CustomOAuth2UserService customOAuth2UserService;

    public SecurityConfig(CustomUserDetailsService userDetailsService,
                          CustomOAuth2UserService customOAuth2UserService) {
        this.userDetailsService = userDetailsService;
        this.customOAuth2UserService = customOAuth2UserService;
    }

    // Mã hoá password cho login
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Provider cho login truyền thống (email/password)
    @Bean
    public DaoAuthenticationProvider authProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    // Cần để AuthController gọi authenticate()
    @Bean
    public AuthenticationManager authenticationManager() {
        return new org.springframework.security.authentication.ProviderManager(authProvider());
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Đăng ký DaoAuthenticationProvider để AuthenticationManager dùng cùng PasswordEncoder + UserDetailsService
                .authenticationProvider(authProvider())
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/auth/**",   // login, register, forgot-password, otp
                                "/otp/**",    // verify/resend OTP cần mở trước khi xác thực
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/oauth2/**"
                        ).permitAll()

                        // Quản lý user: chỉ Admin
                        .requestMatchers("/admin/**").hasAuthority("MANAGE_USERS")

                        // Staff
                        .requestMatchers("/staff/**").hasAnyAuthority("VIEW_CUSTOMERS", "MANAGE_SUBSCRIPTIONS")

                        // Marketer
                        .requestMatchers("/marketing/**").hasAuthority("MANAGE_MARKETING")

                        // Customer Basic
                        .requestMatchers("/user/basic/**").hasAuthority("ACCESS_USER_BASIC")

                        // Customer Pro
                        .requestMatchers("/user/pro/**").hasAuthority("ACCESS_USER_PRO")

                        // Các trang còn lại: cần đăng nhập
                        .anyRequest().authenticated()
                )
                // ❌ Tắt formLogin mặc định, vì ta sẽ xử lý login trong AuthController
                .formLogin(form -> form.disable())

                // OAuth2 login với Google (vẫn giữ nguyên)
                .oauth2Login(oauth2 -> oauth2
                        .loginPage("/auth/login")
                        .defaultSuccessUrl("/home", true)
                        .userInfoEndpoint(userInfo -> userInfo.userService(customOAuth2UserService))
                )

                // Logout
                .logout(logout -> logout
                        .logoutUrl("/auth/logout")
                        .logoutSuccessUrl("/auth/login?logout")
                        .permitAll()
                );

        return http.build();
    }
}
