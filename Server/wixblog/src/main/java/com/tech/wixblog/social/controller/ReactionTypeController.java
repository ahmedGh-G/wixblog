package com.tech.wixblog.social.controller;

import com.tech.wixblog.social.dto.ReactionTypeRequest;
import com.tech.wixblog.social.dto.ReactionTypeResponse;
import com.tech.wixblog.social.dto.UpdateReactionTypeRequest;
import com.tech.wixblog.social.service.ReactionTypeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/reaction-type")
@RequiredArgsConstructor
public class ReactionTypeController {
    private final ReactionTypeService reactionTypeService;

    @GetMapping
    public List<ReactionTypeResponse> getActiveReactionTypes () {
        return reactionTypeService.getActiveReactionTypes();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReactionTypeResponse createReactionType (
            @Valid @RequestBody ReactionTypeRequest request
                                                   ) {
        return reactionTypeService.createReactionType(request);
    }

    @PatchMapping("/{reactionTypeId}")
    public ReactionTypeResponse updateReactionType (
            @PathVariable UUID reactionTypeId,
            @Valid @RequestBody UpdateReactionTypeRequest request
                                                   ) {
        return reactionTypeService.updateReactionType(
                reactionTypeId,
                request
                                                     );
    }

    @PatchMapping("/{reactionTypeId}/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateReactionType (
            @PathVariable UUID reactionTypeId
                                       ) {
        reactionTypeService.deactivateReactionType(reactionTypeId);
    }

    @PatchMapping("/{reactionTypeId}/activate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void activateReactionType (
            @PathVariable UUID reactionTypeId
                                     ) {
        reactionTypeService.activateReactionType(reactionTypeId);
    }
}
