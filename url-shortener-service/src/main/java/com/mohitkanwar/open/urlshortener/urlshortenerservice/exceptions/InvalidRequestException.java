package com.mohitkanwar.open.urlshortener.urlshortenerservice.exceptions;

import lombok.Getter;

public class InvalidRequestException extends RuntimeException {
    @Getter
    private final ExceptionCodes exceptionCode;

    public InvalidRequestException(ExceptionCodes exceptionCode) {
        this.exceptionCode = exceptionCode;
    }

    public InvalidRequestException(String message, ExceptionCodes exceptionCode) {
        super(message);
        this.exceptionCode = exceptionCode;
    }

    public InvalidRequestException(String message, Throwable cause, ExceptionCodes exceptionCode) {
        super(message, cause);
        this.exceptionCode = exceptionCode;
    }

}
