package com.dharshan.urlshortener.controller;

import com.dharshan.urlshortener.model.UrlMapping;
import com.dharshan.urlshortener.service.UrlService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Map;

@RestController
public class UrlController {

    /** JSON body: { "url": "...", "alias": "optional" } */
    public record ShortenRequest(String url, String alias) { }

    private final UrlService service;

    public UrlController(UrlService service) {
        this.service = service;
    }

    // POST /api/shorten  -> create a short link
    @PostMapping("/api/shorten")
    public ResponseEntity<Map<String, Object>> shorten(@RequestBody ShortenRequest request) {
        UrlMapping mapping = service.shorten(request.url(), request.alias());
        String baseUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "shortCode", mapping.getShortCode(),
                "shortUrl", baseUrl + "/" + mapping.getShortCode(),
                "originalUrl", mapping.getOriginalUrl()));
    }

    // GET /aB3xYz  -> redirect to the original URL
    // The regex stops this from swallowing paths like index.html or favicon.ico
    @GetMapping("/{code:[A-Za-z0-9_-]{3,20}}")
    public ResponseEntity<Void> redirect(@PathVariable String code) {
        String target = service.resolveAndCount(code);
        // 302 (temporary) instead of 301, because browsers cache 301s and we would miss clicks
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(target)).build();
    }

    // GET /api/stats/aB3xYz  -> click count and details
    @GetMapping("/api/stats/{code}")
    public Map<String, Object> stats(@PathVariable String code) {
        UrlMapping m = service.getStats(code);
        return Map.of(
                "shortCode", m.getShortCode(),
                "originalUrl", m.getOriginalUrl(),
                "clicks", m.getClickCount(),
                "createdAt", m.getCreatedAt().toString());
    }
}
