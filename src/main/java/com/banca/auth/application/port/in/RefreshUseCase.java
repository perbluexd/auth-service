package com.banca.auth.application.port.in;

import com.banca.auth.application.command.RefreshCommand;
import com.banca.auth.application.model.TokenPair;

public interface RefreshUseCase {

    TokenPair refresh(RefreshCommand command);
}
