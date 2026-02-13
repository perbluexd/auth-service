package com.banca.auth.application.service;

import com.banca.auth.application.command.LoginCommand;
import com.banca.auth.application.error.ErrorCode;
import com.banca.auth.application.error.UnauthorizedException;
import com.banca.auth.application.model.TokenPair;
import com.banca.auth.application.port.in.LoginUseCase;
import com.banca.auth.application.port.out.JwtTokenPort;
import com.banca.auth.application.port.out.PasswordHasherPort;
import com.banca.auth.application.port.out.RefreshTokenRepositoryPort;
import com.banca.auth.application.port.out.UserRepositoryPort;
import com.banca.auth.domain.model.RefreshToken;
import com.banca.auth.domain.model.User;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
@Service
public class LoginService implements LoginUseCase {

    private final UserRepositoryPort userRepository;
    private final PasswordHasherPort passwordHasher;
    private final JwtTokenPort jwtTokenPort;
    private final RefreshTokenRepositoryPort refreshTokenRepository;

    // TTLs simples (los moveremos a properties cuando hagamos JwtProperties)
    private final long accessTokenTtlSeconds = 15 * 60;      // 15 min
    private final long refreshTokenTtlDays = 30;             // 30 días

    public LoginService(UserRepositoryPort userRepository,
                        PasswordHasherPort passwordHasher,
                        JwtTokenPort jwtTokenPort,
                        RefreshTokenRepositoryPort refreshTokenRepository) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.jwtTokenPort = jwtTokenPort;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Override
    public TokenPair login(LoginCommand command) {

        if (command.getEmail() == null || command.getEmail().isBlank()
                || command.getPassword() == null || command.getPassword().isBlank()) {
            throw new UnauthorizedException(ErrorCode.UNAUTHORIZED, "Invalid credentials");
        }

        String emailNormalized = command.getEmail().trim().toLowerCase();

        User user = userRepository.findByEmail(emailNormalized)
                .orElseThrow(() -> new UnauthorizedException(ErrorCode.UNAUTHORIZED, "Invalid credentials"));

        boolean ok = passwordHasher.matches(command.getPassword(), user.getPasswordHash());
        if (!ok) {
            throw new UnauthorizedException(ErrorCode.UNAUTHORIZED, "Invalid credentials");
        }

        // Revocar refresh anteriores (por defecto como pediste)
        refreshTokenRepository.revokeAllByUserId(user.getId());

        String accessToken = jwtTokenPort.generateAccessToken(user);
        String refreshToken = jwtTokenPort.generateRefreshToken(user);

        RefreshToken stored = new RefreshToken(
                UUID.randomUUID(),
                sha256(refreshToken),
                user.getId(),
                Instant.now().plus(refreshTokenTtlDays, ChronoUnit.DAYS),
                false,
                false,
                Instant.now()
        );

        refreshTokenRepository.save(stored);

        return new TokenPair(
                accessToken,
                refreshToken,
                "Bearer",
                accessTokenTtlSeconds
        );
    }

    private static String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return toHex(hashed);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot hash refresh token", e);
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
