package com.mohitkanwar.open.urlshortener.urlshortenerservice.repositories;
import java.util.Optional;

import com.mohitkanwar.open.urlshortener.urlshortenerservice.entities.UrlEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;



@Repository
public interface UrlRepository extends JpaRepository<UrlEntity, Long> {
    Optional<UrlEntity> findByShortUrl(String shortCode);
    boolean existsByShortUrl(String shortCode);
    Optional<UrlEntity> findByLongUrl(String longUrl);
}