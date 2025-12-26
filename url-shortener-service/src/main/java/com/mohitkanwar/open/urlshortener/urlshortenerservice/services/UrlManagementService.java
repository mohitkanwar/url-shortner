package com.mohitkanwar.open.urlshortener.urlshortenerservice.services;

import com.mohitkanwar.open.urlshortener.urlshortenerservice.entities.UrlEntity;
import com.mohitkanwar.open.urlshortener.urlshortenerservice.repositories.UrlRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UrlManagementService {
    private final UrlRepository urlRepository;
    private final UrlEncoderService urlEncoderService;
    public Optional<String> getShortUrl(String longUrl) {
        Optional<UrlEntity> optionalUrl = urlRepository.findByLongUrl(longUrl);
        return optionalUrl.map(UrlEntity::getShortUrl);
    }


    public String createShortUrl(String longUrl) {
        UrlEntity urlEntity = new UrlEntity(longUrl, "");
        urlEntity = urlRepository.save(urlEntity);
        long id = urlEntity.getId();
        urlEntity.setShortUrl(urlEncoderService.encode(id));

        urlRepository.save(urlEntity);

        return urlEntity.getShortUrl();
    }

    public boolean isShortUrlAvailable(String preferedUrl) {
        return !urlRepository.existsByShortUrl(preferedUrl);
    }

    public String createShortUrl(String longUrl, String preferedUrl) {
        UrlEntity urlEntity = new UrlEntity(longUrl, preferedUrl);
        try {

            urlEntity = urlRepository.save(urlEntity);
        } catch (DataIntegrityViolationException e) {
            log.error("Error while saving preferred short URL: {}", preferedUrl, e);
            throw e;
        }

        return urlEntity.getShortUrl();
    }
}