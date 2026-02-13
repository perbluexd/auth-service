package com.banca.auth.application.port.in;

import com.banca.auth.application.command.RegisterCommand;
import com.banca.auth.domain.model.User;

public interface RegisterUseCase {

    User register(RegisterCommand command);
}
