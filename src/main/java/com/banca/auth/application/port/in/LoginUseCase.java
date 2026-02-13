package com.banca.auth.application.port.in;

import com.banca.auth.application.command.LoginCommand;
import com.banca.auth.application.model.TokenPair;

public interface LoginUseCase {

    TokenPair login(LoginCommand command);
}
