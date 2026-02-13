package com.banca.auth.infrastructure.persistence.adapter;

import com.banca.auth.application.port.out.RefreshTokenRepositoryPort;
import com.banca.auth.domain.model.RefreshToken;
import com.banca.auth.infrastructure.persistence.mapper.RefreshTokenPersistenceMapper;
import com.banca.auth.infrastructure.persistence.repository.RefreshTokenJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Component
public class RefreshTokenPersistenceAdapter implements RefreshTokenRepositoryPort {

    private final RefreshTokenJpaRepository repository;
    private final RefreshTokenPersistenceMapper mapper;

    public RefreshTokenPersistenceAdapter(RefreshTokenJpaRepository repository,
                                          RefreshTokenPersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public RefreshToken save(RefreshToken token) {
        return mapper.toDomain(repository.save(mapper.toEntity(token)));
    }

    @Override
    public Optional<RefreshToken> findValidByUserId(UUID userId) {
        return repository
                .findFirstByUserIdAndRevokedFalseAndUsedFalseAndExpiresAtAfterOrderByCreatedAtDesc(userId, Instant.now())
                .map(mapper::toDomain);
    }

    @Override
    @Transactional
    public void revokeAllByUserId(UUID userId) {
        repository.revokeAllByUserId(userId);
    }

    @Override
    @Transactional
    public void markUsed(UUID refreshTokenId) {
        repository.markUsed(refreshTokenId);
    }
}
