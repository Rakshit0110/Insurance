package com.blac.lipas.exception;

public class AuthorizationException extends LipasException {
    private static final long serialVersionUID = 1L;

    public AuthorizationException(String message) {
        super("ERR_UNAUTHORIZED", message);
    }
}
