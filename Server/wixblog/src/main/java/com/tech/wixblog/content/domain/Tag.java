package com.tech.wixblog.content.domain;

import com.tech.wixblog.common.VersionedAudit;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(
        name = "tags",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_tags_name", columnNames = "name"),
                @UniqueConstraint(name = "uk_tags_slug", columnNames = "slug")
        },
        indexes = {
                @Index(name = "idx_tags_active", columnList = "active")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Tag extends VersionedAudit {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @NotBlank
    @Size(max = 60)
    @Column(nullable = false, length = 60)
    private String name;
    @NotBlank
    @Size(max = 80)
    @Column(nullable = false, length = 80)
    private String slug;
    @Column(nullable = false)
    private boolean active = true;
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "tag_categories",
            joinColumns = @JoinColumn(name = "tag_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id"),
            uniqueConstraints = {
                    @UniqueConstraint(
                            name = "uk_tag_categories_tag_category",
                            columnNames = {"tag_id", "category_id"}
                    )
            },
            indexes = {
                    @Index(
                            name = "idx_tag_categories_category",
                            columnList = "category_id"
                    )
            }
    )
    private Set<Category> categories = new HashSet<>();
}