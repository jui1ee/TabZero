package com.tabzero.content;

/** Base for extraction failures; {@code transientFailure} drives retry vs. terminal handling. */
public class ExtractionException extends RuntimeException {

    private final boolean transientFailure;
    private final String errorCode;

    public ExtractionException(String errorCode, String message, boolean transientFailure) {
        super(message);
        this.errorCode = errorCode;
        this.transientFailure = transientFailure;
    }

    public boolean isTransient() {
        return transientFailure;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public static ExtractionException transientFailure(String code, String message) {
        return new ExtractionException(code, message, true);
    }

    public static ExtractionException permanent(String code, String message) {
        return new ExtractionException(code, message, false);
    }
}
