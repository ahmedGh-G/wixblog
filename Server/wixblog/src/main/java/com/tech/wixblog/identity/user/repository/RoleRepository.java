package com.tech.wixblog.identity.user.repository;

import com.tech.wixblog.identity.user.domain.ERole;
import com.tech.wixblog.identity.user.domain.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName (ERole name);
}
