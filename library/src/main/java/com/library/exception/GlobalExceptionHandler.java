package com.library.exception;

import com.library.dto.reponse.Result;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import static com.library.exception.ErrorCode.NOT_FOUND;
import static com.library.exception.ErrorCode.PARAM_ERROR;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Result<?> handleNotFoundException(NotFoundException e) {
        return Result.fail(NOT_FOUND,e.getMessage());
    }
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<?> handleBusinessException(BusinessException e) {
        return Result.fail(PARAM_ERROR,e.getMessage());
    }

    @ExceptionHandler(ValidationException.class)
    public Result<?> handleValidationException(ValidationException e) {
        return Result.fail(e.getMessage());
    }

    @ExceptionHandler(DuplicationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Result<?> handleDuplicationException(DuplicationException e) {
        return Result.fail(e.getMessage());
    }

    @ExceptionHandler(UnauthorizedException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<?> handleUnauthorizedException(UnauthorizedException e) {
        return Result.fail(e.getMessage());
    }

    @ExceptionHandler(NoReservationException.class)
    public Result<?> handleNoReservationException(NoReservationException e) {
        return Result.fail(e.getMessage());
    }

    @ExceptionHandler(ResponseStatusException.class)
    public Result<?> handleResponseStatusException(ResponseStatusException e, HttpServletResponse response) {
        response.setStatus(e.getStatusCode().value());
        return Result.fail(e.getReason());
    }
}
