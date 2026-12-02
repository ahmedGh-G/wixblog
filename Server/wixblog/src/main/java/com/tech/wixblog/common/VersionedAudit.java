package com.tech.wixblog.common;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;

@MappedSuperclass
@Getter
@Setter
public abstract class VersionedAudit extends Audit {
    @Version
    @Column(name = "version", nullable = false)
    private Long version;
}
