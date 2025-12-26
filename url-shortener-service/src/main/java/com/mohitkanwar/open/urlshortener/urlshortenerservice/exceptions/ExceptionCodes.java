package com.mohitkanwar.open.urlshortener.urlshortenerservice.exceptions;

import lombok.Getter;

public enum ExceptionCodes {

    BAD_INPUT ("BAD_INPUT", "Please provide a valid URL to shorten"),
    INVALID_URL_INPUT("INVALID_URL_INPUT", "The input url is not a valid URL pattern. Please pass a URL in the form of https://example.com/pathof/longurl?withOptions=true"),
    ALREADY_USED_CODE("ALREADY_USED_CODE", "The selected shortcode is already used. Please select a different shortcode")
    ;

    @Getter
    private final String code;
    @Getter
    private final String message;

    ExceptionCodes(String code, String message) {
        this.code = code;
        this.message = message;
    }



}
