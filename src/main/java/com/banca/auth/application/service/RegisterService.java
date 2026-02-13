package com.banca.auth.application.service;

import com.banca.auth.application.command.RegisterCommand;
import com.banca.auth.application.error.ConflictException;
import com.banca.auth.application.error.ErrorCode;
import com.banca.auth.application.error.ValidationException;
import com.banca.auth.application.port.in.RegisterUseCase;
import com.banca.auth.application.port.out.PasswordHasherPort;
import com.banca.auth.application.port.out.UserRepositoryPort;
import com.banca.auth.domain.model.Role;
import com.banca.auth.domain.model.User;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
@Service
public class RegisterService implements RegisterUseCase {

    private final UserRepositoryPort userRepository;
    private final PasswordHasherPort passwordHasher;

    public RegisterService(UserRepositoryPort userRepository,
                           PasswordHasherPort passwordHasher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    @Override
    public User register(RegisterCommand command) {

        if (command.getEmail() == null || command.getEmail().isBlank()) {
            throw new ValidationException(ErrorCode.INVALID_EMAIL, "Email is required");
        }

        if (command.getPassword() == null || command.getPassword().isBlank()) {
            throw new ValidationException(ErrorCode.WEAK_PASSWORD, "Password is required");
        }

        if (userRepository.existsByEmail(command.getEmail())) {
            throw new ConflictException(ErrorCode.EMAIL_ALREADY_EXISTS, "Email already exists");
        }

        String hashedPassword = passwordHasher.hash(command.getPassword());

        User user = new User(
                UUID.randomUUID(),
                command.getEmail().trim().toLowerCase(),
                hashedPassword,
                Set.of(Role.USER),
                Instant.now()
        );

        return userRepository.save(user);
    }
}
