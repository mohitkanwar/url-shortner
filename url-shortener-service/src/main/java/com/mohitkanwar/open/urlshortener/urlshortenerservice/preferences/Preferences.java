package com.mohitkanwar.open.urlshortener.urlshortenerservice.preferences;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Getter
@Component
public class Preferences {

    private final boolean duplicateUrlsAllowed;

    public Preferences(@Value("${com.mohitkanwar.open.urlshortener.urlshortenerservice.preferences.duplicate-urls-allowed:false}") boolean duplicateUrlsAllowed) {
        this.duplicateUrlsAllowed = duplicateUrlsAllowed;
    }

}



