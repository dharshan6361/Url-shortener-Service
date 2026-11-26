package com.dharshan.urlshortener.service;

import com.dharshan.urlshortener.model.UrlMapping;
import com.dharshan.urlshortener.repository.UrlMappingRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.security.SecureRandom;

/** All the business logic lives here; the controller only handles HTTP. */
@Service
public class UrlService {

    private static final String ALPHABET =
            "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ"; // Base62
    private static final int CODE_LENGTH = 6;   // 62^6 = ~56 billion combinations
    private static final int MAX_ATTEMPTS = 5;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UrlMappingRepository repository;

    // Constructor injection: Spring passes in the repository automatically
    public UrlService(UrlMappingRepository repository) {
        this.repository = repository;
    }

    public UrlMapping shorten(String originalUrl, String customAlias) {
        validateUrl(originalUrl);

        String code;
        if (customAlias != null && !customAlias.isBlank()) {
            code = customAlias.trim();
            if (!code.matches("[A-Za-z0-9_-]{3,20}")) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Alias must be 3-20 characters: letters, digits, - or _");
            }
            if (repository.existsByShortCode(code)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Alias already taken");
            }
        } else {
            code = generateUniqueCode();
        }
        return repository.save(new UrlMapping(originalUrl.trim(), code));
    }

    /** Look up the target URL and count the click. */
    public String resolveAndCount(String code) {
        UrlMapping mapping = findOrThrow(code);
        repository.incrementClicks(code);
        return mapping.getOriginalUrl();
    }

    public UrlMapping getStats(String code) {
        return findOrThrow(code);
    }

    private UrlMapping findOrThrow(String code) {
        return repository.findByShortCode(code).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Short link not found"));
    }

    private String generateUniqueCode() {
        for (int i = 0; i < MAX_ATTEMPTS; i++) {
            StringBuilder sb = new StringBuilder(CODE_LENGTH);
            for (int j = 0; j < CODE_LENGTH; j++) {
                sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
            }
            String code = sb.toString();
            if (!repository.existsByShortCode(code)) {
                return code;
            }
        }
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                "Could not generate a unique code, please retry");
    }

    private void validateUrl(String url) {
        if (url == null || url.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "URL is required");
        }
        try {
            URI uri = new URI(url.trim());
            String scheme = uri.getScheme();
            boolean httpOnly = "http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme);
            if (!httpOnly || uri.getHost() == null) {
                throw new IllegalArgumentException();
            }
        } catch (Exception e) {
            // Blocking other schemes (javascript:, file:) stops the shortener being abused
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Enter a valid http:// or https:// URL");
        }
    }
}
