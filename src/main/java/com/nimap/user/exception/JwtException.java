package com.nimap.user.exception;

import org.springframework.http.HttpStatus;

public class JwtException extends RuntimeException {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final int statusCode;
    private final String statusDescription;
    private final HttpStatus status;

    public JwtException(String message) {
        super(message);
        this.statusCode = HttpStatus.UNAUTHORIZED.value();
        this.statusDescription = "JWT_VALIDATION_FAILED";
        this.status = HttpStatus.UNAUTHORIZED;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getStatusDescription() {
        return statusDescription;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
