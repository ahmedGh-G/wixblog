package com.tech.wixblog.social.domain;

import com.tech.wixblog.common.VersionedAudit;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(
        name = "reaction_types",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_reaction_type_code",
                        columnNames = "code"
                )
        },
        indexes = {
                @Index(name = "idx_reaction_type_active_order",
                       columnList = "active, display_order")
        }
)
@Getter
@NoArgsConstructor
public class ReactionType extends VersionedAudit {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @NotBlank
    @Size(max = 30)
    @Column(nullable = false, length = 30, unique = true)
    private String code;
    @NotBlank
    @Size(max = 50)
    @Column(nullable = false, length = 50)
    private String label;
    @Column(name = "display_order", nullable = false)
    @NotNull
    @PositiveOrZero
    private Integer displayOrder;
    @Column(nullable = false)
    private boolean active = true;

    public ReactionType (
            String code,
            String label,
            Integer displayOrder
                        ) {
        this.code = normalizeCode(code);
        updateDetails(label, displayOrder);
    }

    public void updateDetails (
            String label,
            Integer displayOrder
                              ) {
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException(
                    "Reaction label cannot be blank."
            );
        }
        if (displayOrder == null || displayOrder < 0) {
            throw new IllegalArgumentException(
                    "Display order must be zero or greater."
            );
        }
        this.label = label.trim();
        this.displayOrder = displayOrder;
    }

    public void deactivate () {
        this.active = false;
    }

    public void activate () {
        this.active = true;
    }

    private String normalizeCode (String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException(
                    "Reaction code cannot be blank."
            );
        }
        return code.trim().toUpperCase();
    }
}
