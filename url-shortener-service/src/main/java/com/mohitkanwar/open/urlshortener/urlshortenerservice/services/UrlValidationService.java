package com.mohitkanwar.open.urlshortener.urlshortenerservice.services;

import org.springframework.stereotype.Service;
import java.net.MalformedURLException;
import java.net.URL;

@Service
public class UrlValidationService {
    public boolean isValidUrl(String input) {
        if (input == null) return false;
        String trimmed = input.trim();
        if (trimmed.isEmpty()) return false;
        // before or after spaces are not allowed
        if(!trimmed.equals(input)) return false;
        try {
            URL url = new URL(trimmed);
            String protocol = url.getProtocol();
            String host = url.getHost();
            return (protocol.equalsIgnoreCase("http") || protocol.equalsIgnoreCase("https"))
                    && host != null && !host.isEmpty();
        } catch (MalformedURLException e) {
            return false;
        }
    }
}