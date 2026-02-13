package com.banca.auth.application.service;

import com.banca.auth.application.command.RefreshCommand;
import com.banca.auth.application.error.ErrorCode;
import com.banca.auth.application.error.UnauthorizedException;
import com.banca.auth.application.model.TokenPair;
import com.banca.auth.application.port.in.RefreshUseCase;
import com.banca.auth.application.port.out.JwtTokenPort;
import com.banca.auth.application.port.out.JwtTokenVerifierPort;
import com.banca.auth.application.port.out.RefreshTokenRepositoryPort;
import com.banca.auth.application.port.out.UserRepositoryPort;
import com.banca.auth.domain.model.RefreshToken;
import com.banca.auth.domain.model.User;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.UUID;
@Service
public class RefreshService implements RefreshUseCase {

    private final JwtTokenVerifierPort jwtTokenVerifier;
    private final JwtTokenPort jwtTokenPort;
    private final RefreshTokenRepositoryPort refreshTokenRepository;
    private final UserRepositoryPort userRepository;

    // Para que TokenPair tenga expiresIn (mismo valor que en login; luego lo moveremos a properties)
    private final long accessTokenTtlSeconds = 15 * 60;

    public RefreshService(JwtTokenVerifierPort jwtTokenVerifier,
                          JwtTokenPort jwtTokenPort,
                          RefreshTokenRepositoryPort refreshTokenRepository,
                          UserRepositoryPort userRepository) {
        this.jwtTokenVerifier = jwtTokenVerifier;
        this.jwtTokenPort = jwtTokenPort;
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
    }

    @Override
    public TokenPair refresh(RefreshCommand command) {

        if (command.getRefreshToken() == null || command.getRefreshToken().isBlank()) {
            throw new UnauthorizedException(ErrorCode.UNAUTHORIZED, "Invalid refresh token");
        }

        // 1) Validar JWT refresh (firma, exp, issuer) y extraer userId
        UUID userId = jwtTokenVerifier.verifyRefreshTokenAndGetUserId(command.getRefreshToken());

        // 2) Buscar refresh token vigente guardado (por userId)
        RefreshToken stored = refreshTokenRepository.findValidByUserId(userId)
                .orElseThrow(() -> new UnauthorizedException(ErrorCode.UNAUTHORIZED, "Invalid refresh token"));

        // 3) Verificar hash(refreshToken) == tokenHash guardado
        String incomingHash = sha256(command.getRefreshToken());
        if (!incomingHash.equals(stored.getTokenHash())) {
            throw new UnauthorizedException(ErrorCode.UNAUTHORIZED, "Invalid refresh token");
        }

        // 4) Validar flags (findValidByUserId ya filtra expiresAt/used/revoked, pero igual dejamos claro)
        if (stored.isRevoked() || stored.isUsed() || stored.getExpiresAt().isBefore(Instant.now())) {
            throw new UnauthorizedException(ErrorCode.UNAUTHORIZED, "Invalid refresh token");
        }

        // 5) Emitir nuevo access token
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException(ErrorCode.UNAUTHORIZED, "Invalid refresh token"));

        String newAccessToken = jwtTokenPort.generateAccessToken(user);

        // Importante:
        // Por simplicidad, NO marcamos used=true aquí, porque eso obligaría a rotar refreshToken.
        // (Si quieres one-time use, en refresh se rota y se devuelve un refresh nuevo.)
        return new TokenPair(
                newAccessToken,
                command.getRefreshToken(),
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
