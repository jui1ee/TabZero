package com.tabzero.content;

import com.tabzero.common.util.UrlNormalizer.NormalizedUrl;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Manages the shared, public content-resource records keyed by canonical URL. */
@Service
public class ContentResourceService {

    private final ContentResourceRepository repository;

    public ContentResourceService(ContentResourceRepository repository) {
        this.repository = repository;
    }

    /** The resolved resource plus whether this call created it (drives job enqueue). */
    public record Holder(ContentResource resource, boolean createdNew) {
    }

    @Transactional
    public Holder getOrCreate(NormalizedUrl normalized) {
        return repository.findByUrlHash(normalized.urlHash())
                .map(r -> new Holder(r, false))
                .orElseGet(() -> create(normalized));
    }

    private Holder create(NormalizedUrl normalized) {
        try {
            ContentResource resource = new ContentResource(
                    normalized.urlHash(), normalized.canonicalUrl(), normalized.domain());
            return new Holder(repository.saveAndFlush(resource), true);
        } catch (DataIntegrityViolationException race) {
            // Another request created it concurrently; reuse that one.
            return repository.findByUrlHash(normalized.urlHash())
                    .map(r -> new Holder(r, false))
                    .orElseThrow(() -> race);
        }
    }
}
