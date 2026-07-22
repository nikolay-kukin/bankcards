package com.nikolaykukin.bankcards.exception;

import com.nikolaykukin.bankcards.dto.ErrorResponseDto;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.OffsetDateTime;
import java.util.List;

@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();
        ErrorResponseDto body = buildError(status.value(), "Validation failed", "Request validation failed",
                request.getDescription(false), details);
        return new ResponseEntity<>(body, headers, status);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleNotFound(NotFoundException ex, WebRequest request) {
        ErrorResponseDto body = buildError(HttpStatus.NOT_FOUND.value(), "Not Found", ex.getMessage(),
                request.getDescription(false), null);
        return new ResponseEntity<>(body, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ForbiddenOperationException.class)
    public ResponseEntity<ErrorResponseDto> handleForbidden(ForbiddenOperationException ex, WebRequest request) {
        ErrorResponseDto body = buildError(HttpStatus.FORBIDDEN.value(), "Forbidden", ex.getMessage(),
                request.getDescription(false), null);
        return new ResponseEntity<>(body, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponseDto> handleIllegalState(IllegalStateException ex, WebRequest request) {
        ErrorResponseDto body = buildError(HttpStatus.BAD_REQUEST.value(), "Bad Request", ex.getMessage(),
                request.getDescription(false), null);
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({BadCredentialsException.class, UsernameNotFoundException.class})
    public ResponseEntity<ErrorResponseDto> handleBadCredentials(Exception ex, WebRequest request) {
        ErrorResponseDto body = buildError(HttpStatus.UNAUTHORIZED.value(), "Unauthorized", "Invalid credentials",
                request.getDescription(false), null);
        return new ResponseEntity<>(body, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleGeneric(Exception ex, WebRequest request) {
        ErrorResponseDto body = buildError(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Internal Server Error",
                "Unexpected error", request.getDescription(false), List.of(ex.getClass().getSimpleName()));
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private ErrorResponseDto buildError(int status, String error, String message,
                                        String path, List<String> details) {
        ErrorResponseDto dto = new ErrorResponseDto();
        dto.setTimestamp(OffsetDateTime.now());
        dto.setStatus(status);
        dto.setError(error);
        dto.setMessage(message);
        dto.setPath(path);
        dto.setDetails(details);
        return dto;
    }
}

