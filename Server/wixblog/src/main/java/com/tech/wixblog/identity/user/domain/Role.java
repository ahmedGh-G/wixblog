package com.tech.wixblog.identity.user.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "roles",
       uniqueConstraints = {
               /*
                * A role name has to be unique. Without this, a duplicated seed row
                * makes findByName return two roles, and the signup endpoint then
                * fails with "Query did not return a unique result" for every new
                * account. The business logic is untouched; this is only a schema
                * guarantee that the lookup the code already performs is sound.
                */
               @UniqueConstraint(name = "uk_roles_name", columnNames = "name")
       })
@Getter
@Setter
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Enumerated(EnumType.STRING)
    @Column(name = "name", nullable = false, length = 20, unique = true)
    private ERole name;

    public Role () {
    }

    public Role (ERole name) {
        this.name = name;
    }

}