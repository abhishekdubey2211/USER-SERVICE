package com.nimap.user.exception;

import com.nimap.user.dto.StandardResponse;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.MethodNotAllowedException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.nio.file.AccessDeniedException;
import java.util.*;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<StandardResponse<Object>> handleDataIntegrityViolationException(
            DataIntegrityViolationException ex, HttpServletRequest request) {

        return new ResponseEntity<>(
                createErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR,
                        "Could not execute statement: Duplicate entry [" + ex.getMessage() + "]",
                        request.getRequestURI()),
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<StandardResponse<Object>> handleConstraintViolationException(
            ConstraintViolationException ex, HttpServletRequest request) {

        String violations = ex.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining("; "));

        return new ResponseEntity<>(
                createErrorResponse(HttpStatus.BAD_REQUEST, violations, request.getRequestURI()),
                HttpStatus.BAD_REQUEST
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<StandardResponse<Object>> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        Map<String, String> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        field -> field.getField(),
                        field -> field.getDefaultMessage(),
                        (existing, replacement) -> existing
                ));

        Map<String, Object> error = new LinkedHashMap<>();
        error.put("errors", fieldErrors);

        return new ResponseEntity<>(
                new StandardResponse<>(HttpStatus.BAD_REQUEST.value(), "VALIDATION_ERROR",
                        Collections.singletonList(error), request.getRequestURI()),
                HttpStatus.BAD_REQUEST
        );
    }

    @ExceptionHandler(CustomException.class)
    public ResponseEntity<StandardResponse<Object>> handleCustomException(CustomException ex, HttpServletRequest request) {
        if (ex.getStatusCode() > 0) {
            return new ResponseEntity<>(
                    createCustomErrorResponse(ex.getStatusCode(), ex.getMessage(), request.getRequestURI()),
                    ex.getStatus() != null ? ex.getStatus() : HttpStatus.BAD_REQUEST
            );
        }
        return new ResponseEntity<>(
                createErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI()),
                HttpStatus.BAD_REQUEST
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<StandardResponse<Object>> handleGlobalException(Exception ex, HttpServletRequest request) {
        return new ResponseEntity<>(
                createErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), request.getRequestURI()),
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }

    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<StandardResponse<Object>> handleNullPointerException(NullPointerException ex, HttpServletRequest request) {
        return new ResponseEntity<>(
                createErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI()),
                HttpStatus.BAD_REQUEST
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<StandardResponse<Object>> handleIllegalArgumentException(IllegalArgumentException ex, HttpServletRequest request) {
        return new ResponseEntity<>(
                createErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI()),
                HttpStatus.BAD_REQUEST
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<StandardResponse<Object>> handleAccessDeniedException(AccessDeniedException ex, HttpServletRequest request) {
        return new ResponseEntity<>(
                createErrorResponse(HttpStatus.FORBIDDEN, ex.getMessage(), request.getRequestURI()),
                HttpStatus.FORBIDDEN
        );
    }
    
    @ExceptionHandler(JwtException.class)
    public ResponseEntity<StandardResponse<Object>> handleJwtException(JwtException ex, HttpServletRequest request) {
        return new ResponseEntity<>(
                createErrorResponse(HttpStatus.UNAUTHORIZED, ex.getMessage(), request.getRequestURI()),
                HttpStatus.UNAUTHORIZED
        );
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<StandardResponse<Object>> handleUnauthorizedException(UnauthorizedException ex, HttpServletRequest request) {
        return new ResponseEntity<>(
                createCustomErrorResponse(ex.getStatusCode(), ex.getMessage(), request.getRequestURI()),
                HttpStatus.UNAUTHORIZED
        );
    }


    @ExceptionHandler(MethodNotAllowedException.class)
    public ResponseEntity<StandardResponse<Object>> handleMethodNotAllowed(MethodNotAllowedException ex, HttpServletRequest request) {
        return new ResponseEntity<>(
                createErrorResponse(HttpStatus.METHOD_NOT_ALLOWED,
                        "HTTP method not allowed for this endpoint " + request.getRequestURI(),
                        request.getRequestURI()),
                HttpStatus.METHOD_NOT_ALLOWED
        );
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<StandardResponse<Object>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        return new ResponseEntity<>(
                createErrorResponse(HttpStatus.METHOD_NOT_ALLOWED,
                        "The requested HTTP method is not supported for this endpoint. " + request.getRequestURI(),
                        request.getRequestURI()),
                HttpStatus.METHOD_NOT_ALLOWED
        );
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<StandardResponse<Object>> handleNoHandlerFound(NoHandlerFoundException ex, HttpServletRequest request) {
        return new ResponseEntity<>(
                createErrorResponse(HttpStatus.NOT_FOUND,
                        "The requested route does not exist: " + request.getRequestURI(),
                        request.getRequestURI()),
                HttpStatus.NOT_FOUND
        );
    }

    // ===========================
    // Private helper methods
    // ===========================

    private StandardResponse<Object> createErrorResponse(HttpStatus status, String message, String path) {
        return new StandardResponse<>(status.value(), message, null, path);
    }

    private StandardResponse<Object> createCustomErrorResponse(int status, String message, String path) {
        return new StandardResponse<>(status, message, null, path);
    }
}
