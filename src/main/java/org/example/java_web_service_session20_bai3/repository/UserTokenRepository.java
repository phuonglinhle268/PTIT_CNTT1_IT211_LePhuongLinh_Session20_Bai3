package org.example.java_web_service_session20_bai3.repository;


import org.example.java_web_service_session20_bai3.entity.UserToken;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserTokenRepository extends JpaRepository<UserToken, Long> {
    Optional<UserToken> findByRefreshToken(String refreshToken);
    List<UserToken> findByUserIdAndIsRevokedFalse(Long userId);
}