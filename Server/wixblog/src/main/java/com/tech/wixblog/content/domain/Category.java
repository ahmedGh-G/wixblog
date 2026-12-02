package com.tech.wixblog.content.domain;

import com.tech.wixblog.common.VersionedAudit;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(
        name = "categories",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_categories_name", columnNames = "name"),
                @UniqueConstraint(name = "uk_categories_slug", columnNames = "slug")
        },
        indexes = {
                @Index(name = "idx_categories_active", columnList = "active")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Category extends VersionedAudit {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String name;
    @NotBlank
    @Size(max = 120)
    @Column(nullable = false, length = 120)
    private String slug;
    @Size(max = 500)
    @Column(length = 500)
    private String description;
    @Column(nullable = false)
    private boolean active = true;
}