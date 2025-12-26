package com.mohitkanwar.open.urlshortener.urlshortenerservice.services;

import com.mohitkanwar.open.urlshortener.urlshortenerservice.repositories.UrlRepository;
import org.springframework.stereotype.Service;

@Service
public class UrlEncoderService {

    private static final String ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final int BASE = ALPHABET.length();
    public  String encode(long value) {
        if (value < 0) {
            throw new IllegalArgumentException("Value must be non-negative");
        }
        if (value == 0) {
            return "0";
        }
        StringBuilder sb = new StringBuilder();
        while (value > 0) {
            int rem = (int) (value % BASE);
            sb.append(ALPHABET.charAt(rem));
            value = value / BASE;
        }
        return sb.reverse().toString();
    }

    public long decode(String str) {
        long result = 0;
        for (int i = 0; i < str.length(); i++) {
            int index = ALPHABET.indexOf(str.charAt(i));
            if (index == -1) {
                throw new IllegalArgumentException("Invalid Base62 character: " + str.charAt(i));
            }
            result = result * BASE + index;
        }
        return result;
    }
}
