package com.banca.auth.application.port.out;

import com.banca.auth.domain.model.User;

public interface JwtTokenPort {

    String generateAccessToken(User user);

    String generateRefreshToken(User user);
}
