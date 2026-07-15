package com.medical.record.exception;

/**
 * Python服务相关异常的基类
 */
public class PythonServiceException extends Exception {

    private static final long serialVersionUID = 1L;

    public PythonServiceException(String message) {
        super(message);
    }

    public PythonServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}