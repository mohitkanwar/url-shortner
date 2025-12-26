package com.mohitkanwar.open.urlshortener.url_redirection_service.repositories;

import com.mohitkanwar.open.urlshortener.url_redirection_service.entities.UrlEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface UrlEntityRepository extends ReactiveCrudRepository<UrlEntity, Long> {
    Mono<UrlEntity> findByShortUrl(String shortUrl);
}