package com.tabzero.item;

import com.tabzero.collection.Collection;
import com.tabzero.content.ContentResource;
import com.tabzero.tag.Tag;
import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/** A per-user library entry pointing at a (possibly shared) content resource. */
@Entity
@Table(name = "saved_items")
@EntityListeners(AuditingEntityListener.class)
public class SavedItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "content_resource_id")
    private ContentResource contentResource;

    @Column(name = "original_url", nullable = false)
    private String originalUrl;

    @Column(name = "canonical_url", nullable = false)
    private String canonicalUrl;

    @Column(name = "url_hash", nullable = false)
    private String urlHash;

    @Column(name = "title_override")
    private String titleOverride;

    @Column(name = "description_override")
    private String descriptionOverride;

    @Column(name = "personal_note")
    private String personalNote;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_surface", nullable = false)
    private SourceSurface sourceSurface = SourceSurface.WEB;

    @Enumerated(EnumType.STRING)
    @Column(name = "reading_status", nullable = false)
    private ReadingStatus readingStatus = ReadingStatus.UNREAD;

    @Column(name = "is_starred", nullable = false)
    private boolean starred = false;

    @Column(name = "is_archived", nullable = false)
    private boolean archived = false;

    @CreatedDate
    @Column(name = "saved_at", nullable = false, updatable = false)
    private Instant savedAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "item_tags",
            joinColumns = @JoinColumn(name = "item_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private Set<Tag> tags = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "item_collections",
            joinColumns = @JoinColumn(name = "item_id"),
            inverseJoinColumns = @JoinColumn(name = "collection_id"))
    private Set<Collection> collections = new HashSet<>();

    protected SavedItem() {
    }

    public SavedItem(
            UUID userId, String originalUrl, String canonicalUrl, String urlHash,
            SourceSurface sourceSurface) {
        this.userId = userId;
        this.originalUrl = originalUrl;
        this.canonicalUrl = canonicalUrl;
        this.urlHash = urlHash;
        this.sourceSurface = sourceSurface;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public ContentResource getContentResource() {
        return contentResource;
    }

    public void setContentResource(ContentResource contentResource) {
        this.contentResource = contentResource;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public String getCanonicalUrl() {
        return canonicalUrl;
    }

    public String getUrlHash() {
        return urlHash;
    }

    public String getTitleOverride() {
        return titleOverride;
    }

    public void setTitleOverride(String titleOverride) {
        this.titleOverride = titleOverride;
    }

    public String getDescriptionOverride() {
        return descriptionOverride;
    }

    public void setDescriptionOverride(String descriptionOverride) {
        this.descriptionOverride = descriptionOverride;
    }

    public String getPersonalNote() {
        return personalNote;
    }

    public void setPersonalNote(String personalNote) {
        this.personalNote = personalNote;
    }

    public SourceSurface getSourceSurface() {
        return sourceSurface;
    }

    public ReadingStatus getReadingStatus() {
        return readingStatus;
    }

    public void setReadingStatus(ReadingStatus readingStatus) {
        this.readingStatus = readingStatus;
    }

    public boolean isStarred() {
        return starred;
    }

    public void setStarred(boolean starred) {
        this.starred = starred;
    }

    public boolean isArchived() {
        return archived;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }

    public Instant getSavedAt() {
        return savedAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(Instant deletedAt) {
        this.deletedAt = deletedAt;
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public Set<Tag> getTags() {
        return tags;
    }

    public Set<Collection> getCollections() {
        return collections;
    }
}
