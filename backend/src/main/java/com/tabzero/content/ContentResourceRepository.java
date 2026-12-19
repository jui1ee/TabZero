package com.tabzero.content;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContentResourceRepository extends JpaRepository<ContentResource, UUID> {

    Optional<ContentResource> findByUrlHash(String urlHash);
}
