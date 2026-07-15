package com.medical.record.exception;

/**
 * Python API调用异常
 */
public class PythonApiCallException extends PythonServiceException {

    private static final long serialVersionUID = 1L;
    private final int statusCode;
    private final String responseBody;

    public PythonApiCallException(String message) {
        super(message);
        this.statusCode = -1;
        this.responseBody = null;
    }

    public PythonApiCallException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = -1;
        this.responseBody = null;
    }

    public PythonApiCallException(String message, int statusCode, String responseBody) {
        super(message);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    public PythonApiCallException(String message, int statusCode, String responseBody, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getResponseBody() {
        return responseBody;
    }
}