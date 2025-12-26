package com.mohitkanwar.open.urlshortener.url_redirection_service.controllers;

import com.mohitkanwar.open.urlshortener.url_redirection_service.services.UrlRedirectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Controller
public class UrlRedirectController {

    @Autowired
    private final UrlRedirectionService redirectionService;

    public UrlRedirectController(UrlRedirectionService redirectionService) {
        this.redirectionService = redirectionService;
    }

    @GetMapping("/{shortCode}")
    public Mono<ResponseEntity<Void>> redirectUrl(
            @PathVariable String shortCode,
            ServerWebExchange exchange) {

        return redirectionService.resolveLongUrl(shortCode)
                .map(longUrl -> ResponseEntity.status(HttpStatus.FOUND)
                        .location(exchange.getRequest().getURI().resolve(longUrl))
                        .build()
                );
    }
}
