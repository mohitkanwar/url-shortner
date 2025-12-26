package com.mohitkanwar.open.urlshortener.url_redirection_service.services;

import com.mohitkanwar.open.urlshortener.url_redirection_service.repositories.UrlEntityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
@Slf4j
public class UrlRedirectionService {
    @Autowired
    private final UrlCacheService cacheService;
    @Autowired
    private final UrlEntityRepository repository;

    public UrlRedirectionService(UrlCacheService cacheService, UrlEntityRepository repository) {
        this.cacheService = cacheService;
        this.repository = repository;
    }

    public Mono<String> resolveLongUrl(String shortCode) {

        return cacheService.getLongUrl(shortCode)
                .flatMap(longUrl -> {
                    // Cache hit → increment click count in background
                    log.info("Cache hit for shortCode: {}", shortCode);
                    updateClickCountAsync(shortCode);
                    return Mono.just(longUrl);
                })
                .switchIfEmpty(
                    // Cache miss → fetch from DB

                        repository.findByShortUrl(shortCode)
                                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND)))
                                .flatMap(entity ->
                                            cacheService.cacheUrl(shortCode, entity.getLongUrl())
                                                .then(updateClickCountAsync(shortCode))
                                                .thenReturn(entity.getLongUrl())
                                )
                );
    }

    private Mono<Void> updateClickCountAsync(String shortCode) {
        log.info("Updating click count for shortCode: {}", shortCode);
        return repository.findByShortUrl(shortCode)
                .flatMap(entity -> {
                    entity.setClickCount(entity.getClickCount() + 1);
                    return repository.save(entity);
                })
                .then()
                .subscribeOn(Schedulers.boundedElastic()) // Run async
                .onErrorResume(e -> Mono.empty()); // avoid breaking redirect
    }
}
