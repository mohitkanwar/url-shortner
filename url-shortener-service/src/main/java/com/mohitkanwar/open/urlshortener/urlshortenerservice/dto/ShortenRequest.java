package com.mohitkanwar.open.urlshortener.urlshortenerservice.dto;


public record ShortenRequest(String url, String preferredUrl) {
    public ShortenRequest(String url) {
        this(url, null);
    }
}