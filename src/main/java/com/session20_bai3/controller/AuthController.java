package com.session20_bai3.controller;

import com.session20_bai3.dto.LoginRequest;
import com.session20_bai3.dto.LoginResponse;
import com.session20_bai3.dto.RefreshRequest;
import com.session20_bai3.dto.UserRegisterRequest;
import com.session20_bai3.entity.AppUser;
import com.session20_bai3.security.CustomUserDetails;
import com.session20_bai3.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/inventory/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody UserRegisterRequest request) {
        try {
            AppUser user = authService.register(request);
            return ResponseEntity.ok(Map.of(
                    "message", "Đăng ký tài khoản thành công.",
                    "username", user.getUsername()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.login(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody RefreshRequest request) {
        try {
            LoginResponse response = authService.refreshToken(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof CustomUserDetails) {
                AppUser currentUser = ((CustomUserDetails) principal).getAppUser();
                authService.logout(currentUser);
                SecurityContextHolder.clearContext();
                return ResponseEntity.ok(Map.of("message", "Đăng xuất thành công."));
            }
            return ResponseEntity.status(401).body(Map.of("message", "Bạn chưa đăng nhập hoặc phiên làm việc không hợp lệ."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
