package com.tech.wixblog.media.domain;

import com.tech.wixblog.identity.user.domain.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/**
 * Ledger entry for one uploaded image.
 * <p>
 * Deliberately not an {@code AuditableEntity}: the media module keeps its own
 * timestamps (only {@link #deletedAt}), because the upload lifecycle is driven by
 * the cleanup sweep rather than by the JPA auditing machinery.
 */
@Entity
@Table(
        name = "media_assets",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_media_assets_storage_key",
                        columnNames = "storage_key"
                )
        },
        indexes = {
                @Index(
                        name = "idx_media_assets_owner",
                        columnList = "owner_id"
                ),
                @Index(
                        name = "idx_media_assets_deleted_at",
                        columnList = "deleted_at"
                ),
                @Index(
                        name = "idx_media_assets_public_url",
                        columnList = "public_url"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MediaAsset {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(
            name = "storage_key",
            nullable = false,
            length = 300
    )
    private String storageKey;

    @Column(
            name = "public_url",
            nullable = false,
            length = 1000
    )
    private String publicUrl;

    /**
     * The kind of content this asset carries.
     * <p>
     * Persisted, because the type is a property of the bytes rather than of the
     * upload that produced them.
     */
    @Enumerated(EnumType.STRING)
    @Column(
            name = "media_type",
            nullable = false,
            length = 20
    )
    private MediaType mediaType = MediaType.IMAGE;

    /**
     * The purpose the upload was made for.
     * <p>
     * Non-persisted: it drives storage layout and validation at upload time, but
     * the rendered page does not care which scope created an asset. Persisting it
     * would let the schema drift out of step with the enum.
     */
    @Transient
    private MediaScope scope;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "owner_id",
            nullable = false
    )
    private User owner;

    @Column(
            name = "original_filename",
            length = 255
    )
    private String originalFilename;

    @Column(
            name = "content_type",
            nullable = false,
            length = 100
    )
    private String contentType;

    @Column(
            name = "size_bytes",
            nullable = false
    )
    private long sizeBytes;

    @Column(name = "width")
    private Integer width;

    @Column(name = "height")
    private Integer height;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    public MediaAsset (
            String storageKey,
            String publicUrl,
            MediaScope scope,
            User owner,
            String originalFilename,
            String contentType,
            long sizeBytes,
            Integer width,
            Integer height
                        ) {
        this.storageKey = storageKey;
        this.publicUrl = publicUrl;
        this.scope = scope;
        this.owner = owner;
        this.originalFilename = originalFilename;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
        this.width = width;
        this.height = height;
        this.mediaType = MediaType.IMAGE;
    }

    public void markDeleted () {
        if (this.deletedAt == null) {
            this.deletedAt = Instant.now();
        }
    }

    public boolean isDeleted () {
        return this.deletedAt != null;
    }

    public boolean isOwnedBy (UUID userId) {
        return this.owner != null && this.owner.getId() != null && this.owner.getId().equals(userId);
    }
}