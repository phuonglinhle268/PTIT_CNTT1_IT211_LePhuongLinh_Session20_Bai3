package org.example.java_web_service_session20_bai3.service;

import lombok.RequiredArgsConstructor;
import org.example.java_web_service_session20_bai3.dto.request.LoginRequest;
import org.example.java_web_service_session20_bai3.dto.response.AuthResponse;
import org.example.java_web_service_session20_bai3.entity.AppUser;
import org.example.java_web_service_session20_bai3.entity.UserToken;
import org.example.java_web_service_session20_bai3.repository.AppUserRepository;
import org.example.java_web_service_session20_bai3.repository.UserTokenRepository;
import org.example.java_web_service_session20_bai3.security.CustomUserDetails;
import org.example.java_web_service_session20_bai3.security.jwt.JwtTokenProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final AppUserRepository appUserRepository;
    private final UserTokenRepository userTokenRepository;
    private final PasswordEncoder passwordEncoder;



    public AuthResponse login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        AppUser user = appUserRepository.findByUsername(loginRequest.getUsername()).orElseThrow();

        String accessToken = jwtTokenProvider.generateAccessToken(authentication);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId());

        UserToken tokenSession = new UserToken();
        tokenSession.setRefreshToken(refreshToken);
        tokenSession.setUser(user);
        tokenSession.setExpiryDate(LocalDateTime.now().plusDays(3));
        userTokenRepository.save(tokenSession);

        return new AuthResponse(accessToken, refreshToken, List.of("ROLE_USER"));
    }

    @Transactional
    public AuthResponse refreshToken(String refreshToken) {
        UserToken tokenEntity = userTokenRepository.findByRefreshToken(refreshToken)
                .orElseThrow(() -> new RuntimeException("Refresh token không hợp lệ"));

        if (tokenEntity.isRevoked() || tokenEntity.isExpired() ||
                tokenEntity.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Refresh token hết hạn");
        }

        AppUser user = tokenEntity.getUser();
        Authentication auth = new UsernamePasswordAuthenticationToken(
                new CustomUserDetails(user), null, List.of());

        String newAccessToken = jwtTokenProvider.generateAccessToken(auth);
        return new AuthResponse(newAccessToken, refreshToken, List.of("ROLE_USER"));
    }

    @Transactional
    public void logout() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        AppUser user = appUserRepository.findByUsername(username).orElseThrow();

        List<UserToken> activeTokens = userTokenRepository.findByUserIdAndIsRevokedFalse(user.getId());
        activeTokens.forEach(token -> token.setRevoked(true));
        userTokenRepository.saveAll(activeTokens);
    }
}
