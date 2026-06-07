package com.session20_bai3.service;

import com.session20_bai3.dto.LoginRequest;
import com.session20_bai3.dto.LoginResponse;
import com.session20_bai3.dto.RefreshRequest;
import com.session20_bai3.dto.UserRegisterRequest;
import com.session20_bai3.entity.AppUser;
import com.session20_bai3.entity.UserToken;
import com.session20_bai3.repository.AppUserRepository;
import com.session20_bai3.repository.UserTokenRepository;
import com.session20_bai3.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthService {

    private final AppUserRepository userRepository;
    private final UserTokenRepository userTokenRepository;
    private final JwtTokenProvider tokenProvider;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AppUserRepository userRepository,
                       UserTokenRepository userTokenRepository,
                       JwtTokenProvider tokenProvider,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userTokenRepository = userTokenRepository;
        this.tokenProvider = tokenProvider;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AppUser register(UserRegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Tên đăng nhập đã tồn tại trong hệ thống.");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email đã được sử dụng.");
        }

        AppUser user = AppUser.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .build();

        return userRepository.save(user);
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        AppUser user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Tên đăng nhập hoặc mật khẩu không chính xác."));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Tên đăng nhập hoặc mật khẩu không chính xác.");
        }

        String accessToken = tokenProvider.generateAccessToken(user.getUsername());
        String refreshToken = tokenProvider.generateRefreshToken(user.getUsername());

        UserToken userToken = UserToken.builder()
                .refreshToken(refreshToken)
                .isRevoked(false)
                .isExpired(false)
                .user(user)
                .build();

        userTokenRepository.save(userToken);

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Transactional
    public LoginResponse refreshToken(RefreshRequest request) {
        String refreshToken = request.getRefreshToken();

        if (!tokenProvider.validateToken(refreshToken)) {
            throw new RuntimeException("Refresh Token không hợp lệ hoặc đã hết hạn.");
        }

        UserToken userToken = userTokenRepository.findByRefreshToken(refreshToken)
                .orElseThrow(() -> new RuntimeException("Refresh Token không tồn tại trong hệ thống."));

        if (userToken.isRevoked() || userToken.isExpired()) {
            throw new RuntimeException("Refresh Token đã bị thu hồi hoặc đã hết hạn.");
        }

        String username = tokenProvider.getUsernameFromToken(refreshToken);
        String newAccessToken = tokenProvider.generateAccessToken(username);

        return LoginResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Transactional
    public void logout(AppUser currentUser) {
        if (currentUser == null) {
            throw new RuntimeException("Không tìm thấy thông tin người dùng hiện tại.");
        }

        List<UserToken> activeTokens = userTokenRepository.findAllActiveTokensByUserId(currentUser.getId());
        
        // Sử dụng Java Stream API thay vì vòng lặp truyền thống
        activeTokens.stream().forEach(token -> token.setRevoked(true));
        
        userTokenRepository.saveAll(activeTokens);
    }
}
