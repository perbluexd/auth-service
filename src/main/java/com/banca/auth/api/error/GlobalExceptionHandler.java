package com.banca.auth.api.error;

import com.banca.auth.application.error.BusinessException;
import com.banca.auth.application.error.ConflictException;
import com.banca.auth.application.error.UnauthorizedException;
import com.banca.auth.application.error.ValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleValidation(ValidationException ex, HttpServletRequest request) {
        return new ApiError(
                ex.getErrorCode().name(),
                ex.getMessage(),
                request.getRequestURI()
        );
    }

    @ExceptionHandler(ConflictException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError handleConflict(ConflictException ex, HttpServletRequest request) {
        return new ApiError(
                ex.getErrorCode().name(),
                ex.getMessage(),
                request.getRequestURI()
        );
    }

    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleBusiness(BusinessException ex, HttpServletRequest request) {
        return new ApiError(
                ex.getErrorCode().name(),
                ex.getMessage(),
                request.getRequestURI()
        );
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiError handleGeneric(Exception ex, HttpServletRequest request) {
        return new ApiError(
                "INTERNAL_ERROR",
                "Unexpected error",
                request.getRequestURI()
        );
    }
    @ExceptionHandler(UnauthorizedException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ApiError handleUnauthorized(UnauthorizedException ex, HttpServletRequest request) {
        return new ApiError(
                ex.getErrorCode().name(),
                ex.getMessage(),
                request.getRequestURI()
        );
    }

}
