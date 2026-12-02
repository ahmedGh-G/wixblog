package com.tech.wixblog.social.repository;

import com.tech.wixblog.social.domain.ReactionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

import java.util.List;
import java.util.Optional;

public interface ReactionTypeRepository
        extends JpaRepository<ReactionType, UUID> {
    Optional<ReactionType> findByCode (String code);

    Optional<ReactionType> findByCodeAndActiveTrue (String code);

    boolean existsByCode (String code);

    List<ReactionType> findAllByActiveTrueOrderByDisplayOrderAsc ();


}
