package com.blac.lipas.exception;

public class LipasException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final String errorCode;

    public LipasException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public LipasException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
