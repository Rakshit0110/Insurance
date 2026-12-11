package com.blac.lipas.exception;

public class BusinessRuleException extends LipasException {
    private static final long serialVersionUID = 1L;

    public BusinessRuleException(String message) {
        super("ERR_BUSINESS_RULE", message);
    }

    public BusinessRuleException(String errorCode, String message) {
        super(errorCode, message);
    }
}
