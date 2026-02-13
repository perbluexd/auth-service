package com.banca.auth.api.controller;

import com.banca.auth.api.dto.AuthResponse;
import com.banca.auth.api.dto.LoginRequest;
import com.banca.auth.api.dto.RefreshRequest;
import com.banca.auth.api.dto.RegisterRequest;
import com.banca.auth.api.dto.UserResponse;
import com.banca.auth.api.mapper.AuthApiMapper;
import com.banca.auth.application.model.TokenPair;
import com.banca.auth.application.port.in.LoginUseCase;
import com.banca.auth.application.port.in.RefreshUseCase;
import com.banca.auth.application.port.in.RegisterUseCase;
import com.banca.auth.domain.model.User;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final RegisterUseCase registerUseCase;
    private final LoginUseCase loginUseCase;
    private final RefreshUseCase refreshUseCase;
    private final AuthApiMapper mapper;

    public AuthController(RegisterUseCase registerUseCase,
                          LoginUseCase loginUseCase,
                          RefreshUseCase refreshUseCase,
                          AuthApiMapper mapper) {
        this.registerUseCase = registerUseCase;
        this.loginUseCase = loginUseCase;
        this.refreshUseCase = refreshUseCase;
        this.mapper = mapper;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@RequestBody RegisterRequest request) {
        User user = registerUseCase.register(mapper.toCommand(request));
        return mapper.toResponse(user);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        TokenPair tokenPair = loginUseCase.login(mapper.toCommand(request));
        return mapper.toResponse(tokenPair);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@RequestBody RefreshRequest request) {
        TokenPair tokenPair = refreshUseCase.refresh(mapper.toCommand(request));
        return mapper.toResponse(tokenPair);
    }
}
