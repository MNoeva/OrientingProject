package com.orienting.service.service;

import com.orienting.service.entity.RefreshTokenEntity;
import com.orienting.service.entity.UserEntity;
import com.orienting.service.exception.InvalidRefreshTokenException;
import com.orienting.service.exception.NoExistedException;
import com.orienting.service.repository.RefreshTokenRepository;
import com.orienting.service.util.Messages;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
@Slf4j
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final SecureRandom secureRandom = new SecureRandom();
    private final long refreshExpiration;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, @Value("${jwt.refresh-expiration}") long refreshExpiration) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshExpiration = refreshExpiration;
    }

    @Transactional
    public String createRefreshToken(UserEntity user) {
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        String hashToken = hashToken(rawToken);
        RefreshTokenEntity refreshToken = new RefreshTokenEntity();
        refreshToken.setTokenHash(hashToken);
        refreshToken.setUser(user);
        refreshToken.setExpiryDate(Instant.now().plusMillis(refreshExpiration));
        refreshTokenRepository.save(refreshToken);
        log.info(Messages.SUCCESSFULLY_REFRESH_TOKEN_CREATION);

        return rawToken;
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            log.error(Messages.CANNOT_FIND_ALGORITHM);
            throw new NoExistedException(Messages.CANNOT_FIND_ALGORITHM);
        }
    }

    public RefreshTokenEntity validateRefreshToken(String rawToken) {
        String hash = hashToken(rawToken);
        RefreshTokenEntity token = refreshTokenRepository.findByTokenHash(hash).orElseThrow(() -> new NoExistedException(Messages.REFRESH_TOKEN_NOT_FOUND));
        if (token.isRevoked()) {
            throwException(Messages.REFRESH_TOKEN_REVOKED);
        }
        if (token.getExpiryDate().isBefore(Instant.now())) {
            throwException(Messages.REFRESH_TOKEN_EXPIRED);
        }
        return token;
    }

    @Transactional
    public void revokeToken(RefreshTokenEntity token) {
        token.setRevoked(true);
        refreshTokenRepository.save(token);
    }

    private void throwException(String message) {
        log.error(message);
        throw new InvalidRefreshTokenException(message);
    }

}
