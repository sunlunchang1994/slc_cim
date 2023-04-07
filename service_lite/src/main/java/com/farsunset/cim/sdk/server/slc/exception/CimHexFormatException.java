package com.farsunset.cim.sdk.server.slc.exception;

/**
 * @Description:
 * @Author: sunlunchang
 * @CreateDate: 2022/03/23 下午 4:17
 */
public class CimHexFormatException extends RuntimeException {
    public CimHexFormatException() {
    }

    public CimHexFormatException(String message) {
        super(message);
    }

    public CimHexFormatException(String message, Throwable cause) {
        super(message, cause);
    }

    public CimHexFormatException(Throwable cause) {
        super(cause);
    }

    public CimHexFormatException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
