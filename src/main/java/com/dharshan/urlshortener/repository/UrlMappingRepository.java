package com.dharshan.urlshortener.repository;

import com.dharshan.urlshortener.model.UrlMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * No implementation needed: Spring Data builds the SQL from the method names.
 * findByShortCode -> SELECT * FROM url_mapping WHERE short_code = ?
 */
public interface UrlMappingRepository extends JpaRepository<UrlMapping, Long> {

    Optional<UrlMapping> findByShortCode(String shortCode);

    boolean existsByShortCode(String shortCode);

    // One atomic SQL UPDATE, so 100 simultaneous clicks are all counted correctly.
    @Modifying
    @Transactional
    @Query("update UrlMapping u set u.clickCount = u.clickCount + 1 where u.shortCode = :code")
    void incrementClicks(@Param("code") String code);
}
