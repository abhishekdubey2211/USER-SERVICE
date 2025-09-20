package com.nimap.user.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedException extends CustomException {
    /**
	 * 
	 */
	private static final long serialVersionUID = -3874053479609933945L;

	public UnauthorizedException(String message) {
        super(HttpStatus.UNAUTHORIZED.value(), "UNAUTHORIZED", message, HttpStatus.UNAUTHORIZED);
    }

    public UnauthorizedException(String message, int code) {
        super(code, "UNAUTHORIZED", message, HttpStatus.UNAUTHORIZED);
    }
}
