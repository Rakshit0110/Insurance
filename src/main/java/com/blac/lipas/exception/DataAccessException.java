package com.blac.lipas.exception;

public class DataAccessException extends LipasException {
    private static final long serialVersionUID = 1L;

    public DataAccessException(String message, Throwable cause) {
        super("ERR_DATA_ACCESS", message, cause);
    }

    public DataAccessException(String message) {
        super("ERR_DATA_ACCESS", message);
    }
}
