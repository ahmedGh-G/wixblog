package com.tech.wixblog.content.controller;

import com.tech.wixblog.content.dto.RejectTagSuggestionRequest;
import com.tech.wixblog.content.dto.TagSuggestionRequest;
import com.tech.wixblog.content.dto.TagSuggestionResponse;
import com.tech.wixblog.content.service.TagSuggestionService;
import com.tech.wixblog.identity.security.UserDetailsImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/tag-suggestion")
@RequiredArgsConstructor
public class TagSuggestionController {
    private final TagSuggestionService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TagSuggestionResponse submit (@Valid @RequestBody TagSuggestionRequest request,
                                         @AuthenticationPrincipal
                                         UserDetailsImpl userDetails) {
        return service.submit(request, userDetails.getId());
    }

    @GetMapping("/me")
    public Page<TagSuggestionResponse> mine (Pageable pageable, @AuthenticationPrincipal
    UserDetailsImpl userDetails) {
        return service.getMySuggestions(pageable, userDetails.getId());
    }

    @GetMapping("/admin/pending")
    /* @PreAuthorize("hasRole('ADMIN')")*/
    public Page<TagSuggestionResponse> pending (@ParameterObject @PageableDefault(size = 20 , sort = "createdAt",
                                                                                  direction =
            Sort.Direction.ASC) Pageable pageable) {
        return service.getPending(pageable);
    }

    @PostMapping("/admin/{id}/approve")
    /*@PreAuthorize("hasRole('ADMIN')")*/
    public TagSuggestionResponse approve (@PathVariable UUID id, @AuthenticationPrincipal
    UserDetailsImpl userDetails) {
        return service.approve(id, userDetails.getId());
    }

    @PostMapping("/admin/{id}/reject")
    /*  @PreAuthorize("hasRole('ADMIN')")*/
    public TagSuggestionResponse reject (@PathVariable UUID id, @AuthenticationPrincipal
                                         UserDetailsImpl userDetails,
                                         @Valid @RequestBody RejectTagSuggestionRequest request) {
        return service.reject(id, request.feedback(), userDetails.getId());
    }
}
