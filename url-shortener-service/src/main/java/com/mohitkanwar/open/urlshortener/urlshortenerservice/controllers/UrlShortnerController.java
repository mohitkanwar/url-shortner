package com.mohitkanwar.open.urlshortener.urlshortenerservice.controllers;

import com.mohitkanwar.open.urlshortener.urlshortenerservice.dto.ShortenRequest;
import com.mohitkanwar.open.urlshortener.urlshortenerservice.dto.ShortenResponse;
import com.mohitkanwar.open.urlshortener.urlshortenerservice.exceptions.ExceptionCodes;
import com.mohitkanwar.open.urlshortener.urlshortenerservice.exceptions.InvalidRequestException;
import com.mohitkanwar.open.urlshortener.urlshortenerservice.preferences.Preferences;
import com.mohitkanwar.open.urlshortener.urlshortenerservice.services.UrlManagementService;
import com.mohitkanwar.open.urlshortener.urlshortenerservice.services.UrlValidationService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;


import lombok.RequiredArgsConstructor;

import java.util.Optional;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
public class UrlShortnerController {

    private final UrlValidationService urlValidationService;
    private final UrlManagementService urlManagementService;
    private final Preferences preferences;

    @PostMapping("/shorten")
    public ResponseEntity<ShortenResponse> shorten(@RequestBody ShortenRequest request) {
        if (request == null || request.url() == null || request.url().isBlank()) {
            log.error("Incoming request body is empty");
           throw new InvalidRequestException(ExceptionCodes.BAD_INPUT);
        }

        if(!urlValidationService.isValidUrl(request.url())) {
            log.error("Invalid URL received.");
            throw new InvalidRequestException(ExceptionCodes.INVALID_URL_INPUT);
        }

        boolean requestForPreferredShortcode = StringUtils.hasLength(request.preferredUrl());
        boolean isSelectedShortCodeAvailable = !urlManagementService.isShortUrlAvailable(request.preferredUrl());
        if(requestForPreferredShortcode && isSelectedShortCodeAvailable) {
            log.error("Url already in use: {}", request.preferredUrl());
            throw new InvalidRequestException(ExceptionCodes.ALREADY_USED_CODE);
        }

        String originalUrl = request.url();
        String shortUrlString = null;
        if(requestForPreferredShortcode) {
            shortUrlString = urlManagementService.createShortUrl(originalUrl, request.preferredUrl());
        } else {
            Optional<String> existingShortUrl = preferences.isDuplicateUrlsAllowed()
                    ? Optional.empty()
                    : urlManagementService.getShortUrl(originalUrl);

             shortUrlString = existingShortUrl
                    .orElseGet(() -> urlManagementService.createShortUrl(originalUrl));
        }

        ShortenResponse shortenResponse = new ShortenResponse(originalUrl, shortUrlString);
        return ResponseEntity.ok(shortenResponse);

    }

}