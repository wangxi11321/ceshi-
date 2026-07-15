package com.medical.record.exception;

/**
 * Python服务响应解析异常
 */
public class PythonResponseParseException extends PythonServiceException {

    private static final long serialVersionUID = 1L;
    private final String responseBody;

    public PythonResponseParseException(String message) {
        super(message);
        this.responseBody = null;
    }

    public PythonResponseParseException(String message, Throwable cause) {
        super(message, cause);
        this.responseBody = null;
    }

    public PythonResponseParseException(String message, String responseBody) {
        super(message);
        this.responseBody = responseBody;
    }

    public PythonResponseParseException(String message, String responseBody, Throwable cause) {
        super(message, cause);
        this.responseBody = responseBody;
    }

    public String getResponseBody() {
        return responseBody;
    }
}