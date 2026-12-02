package com.tech.wixblog.common;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
public abstract class Audit {
    @CreatedDate
    @Column(name = "Created_At", nullable = false, updatable = false)
    private Instant createdAt;
    @LastModifiedDate
    @Column(name = "Last_Update_At", nullable = false)
    private Instant updatedAt;
}
