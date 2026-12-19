package com.tabzero.content;

import com.tabzero.common.persistence.Auditable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * Shared, public metadata for a canonical URL. Holds only information that is
 * safe to share across users — never user-private content.
 */
@Entity
@Table(name = "content_resources")
public class ContentResource extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "url_hash", nullable = false)
    private String urlHash;

    @Column(name = "canonical_url", nullable = false)
    private String canonicalUrl;

    @Column(name = "title")
    private String title;

    @Column(name = "description")
    private String description;

    @Column(name = "site_name")
    private String siteName;

    @Column(name = "domain")
    private String domain;

    @Column(name = "thumbnail_url")
    private String thumbnailUrl;

    @Column(name = "content_type")
    private String contentType;

    @Column(name = "extracted_text")
    private String extractedText;

    @Enumerated(EnumType.STRING)
    @Column(name = "extraction_status", nullable = false)
    private ExtractionStatus extractionStatus = ExtractionStatus.PENDING;

    @Column(name = "last_extracted_at")
    private Instant lastExtractedAt;

    protected ContentResource() {
    }

    public ContentResource(String urlHash, String canonicalUrl, String domain) {
        this.urlHash = urlHash;
        this.canonicalUrl = canonicalUrl;
        this.domain = domain;
    }

    public UUID getId() {
        return id;
    }

    public String getUrlHash() {
        return urlHash;
    }

    public String getCanonicalUrl() {
        return canonicalUrl;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSiteName() {
        return siteName;
    }

    public void setSiteName(String siteName) {
        this.siteName = siteName;
    }

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public String getExtractedText() {
        return extractedText;
    }

    public void setExtractedText(String extractedText) {
        this.extractedText = extractedText;
    }

    public ExtractionStatus getExtractionStatus() {
        return extractionStatus;
    }

    public void setExtractionStatus(ExtractionStatus extractionStatus) {
        this.extractionStatus = extractionStatus;
    }

    public Instant getLastExtractedAt() {
        return lastExtractedAt;
    }

    public void setLastExtractedAt(Instant lastExtractedAt) {
        this.lastExtractedAt = lastExtractedAt;
    }
}
