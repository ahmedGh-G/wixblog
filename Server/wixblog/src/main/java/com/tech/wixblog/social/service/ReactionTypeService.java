package com.tech.wixblog.social.service;

import com.tech.wixblog.social.domain.ReactionType;
import com.tech.wixblog.social.dto.ReactionTypeRequest;
import com.tech.wixblog.social.dto.ReactionTypeResponse;
import com.tech.wixblog.social.dto.UpdateReactionTypeRequest;
import com.tech.wixblog.social.mapper.ReactionMapper;
import com.tech.wixblog.social.repository.ReactionTypeRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReactionTypeService {
    private final ReactionTypeRepository reactionTypeRepository;
    private final ReactionMapper reactionMapper;

    public List<ReactionTypeResponse> getActiveReactionTypes () {
        return reactionTypeRepository
                .findAllByActiveTrueOrderByDisplayOrderAsc()
                .stream()
                .map(reactionMapper::toTypeResponse)
                .toList();
    }

    @Transactional
    public ReactionTypeResponse createReactionType (
            ReactionTypeRequest request
                                                   ) {
        String code = request.code().trim().toUpperCase();
        if (reactionTypeRepository.existsByCode(code)) {
            throw new IllegalArgumentException(
                    "A reaction type with this code already exists."
            );
        }
        ReactionType reactionType = new ReactionType(
                code,
                request.label(),
                request.displayOrder()
        );
        return reactionMapper.toTypeResponse(
                reactionTypeRepository.save(reactionType)
                                            );
    }

    @Transactional
    public ReactionTypeResponse updateReactionType (
            UUID reactionTypeId,
            UpdateReactionTypeRequest request
                                                   ) {
        ReactionType reactionType = getReactionType(reactionTypeId);
        reactionType.updateDetails(
                request.label(),
                request.displayOrder()
                                  );
        return reactionMapper.toTypeResponse(reactionType);
    }

    @Transactional
    public void deactivateReactionType (UUID reactionTypeId) {
        ReactionType reactionType = getReactionType(reactionTypeId);
        reactionType.deactivate();
    }

    @Transactional
    public void activateReactionType (UUID reactionTypeId) {
        ReactionType reactionType = getReactionType(reactionTypeId);
        reactionType.activate();
    }

    private ReactionType getReactionType (UUID id) {
        return reactionTypeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Reaction type not found."
                                   ));
    }
}