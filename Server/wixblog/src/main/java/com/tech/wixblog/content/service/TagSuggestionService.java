package com.tech.wixblog.content.service;

import com.tech.wixblog.content.domain.Category;
import com.tech.wixblog.content.domain.Tag;
import com.tech.wixblog.content.domain.TagSuggestion;
import com.tech.wixblog.content.domain.TagSuggestionStatus;
import com.tech.wixblog.content.dto.TagSuggestionRequest;
import com.tech.wixblog.content.dto.TagSuggestionResponse;
import com.tech.wixblog.content.mapper.TagSuggestionMapper;
import com.tech.wixblog.content.repository.CategoryRepository;
import com.tech.wixblog.content.repository.TagRepository;
import com.tech.wixblog.content.repository.TagSuggestionRepository;
import com.tech.wixblog.common.exception.ContentConflictException;
import com.tech.wixblog.common.exception.ContentNotFoundException;
import com.tech.wixblog.common.exception.InvalidContentStateException;
import com.tech.wixblog.identity.user.domain.User;
import com.tech.wixblog.identity.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class TagSuggestionService {
    private final TagSuggestionRepository suggestionRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final TagSuggestionMapper mapper;
    private final UserRepository userRepository;

    public TagSuggestionResponse submit (TagSuggestionRequest request, Long userId) {
        User author = userRepository.findById(userId).orElseThrow(
                () -> new UsernameNotFoundException(
                        "user not found"
                ));
        Category category = categoryRepository.findById(request.categoryId()).orElseThrow(
                () -> new ContentNotFoundException("Category not found."));
        if (!category.isActive()) throw new InvalidContentStateException(
                "Cannot suggest a tag for an inactive category.");
        if (tagRepository.existsByNameIgnoreCase(request.name()))
            throw new ContentConflictException("A tag with this name already exists.");
        if (suggestionRepository.existsByNameIgnoreCaseAndCategory_IdAndStatus(request.name(),
                                                                               category.getId(),
                                                                               TagSuggestionStatus.PENDING))
            throw new ContentConflictException(
                    "A pending suggestion with this name already exists for this category.");
        TagSuggestion s = new TagSuggestion();
        s.setName(request.name().trim());
        s.setDescription(request.description());
        s.setCategory(category);
        s.setAuthor(author);
        s.setStatus(TagSuggestionStatus.PENDING);
        return mapper.toResponse(suggestionRepository.save(s));
    }

    @Transactional(readOnly = true)
    public Page<TagSuggestionResponse> getMySuggestions (Pageable pageable, Long userId) {
        return suggestionRepository.findAllByAuthorId(userId,
                                                      pageable).map(mapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<TagSuggestionResponse> getPending (Pageable pageable) {
        return suggestionRepository.findAllByStatus(TagSuggestionStatus.PENDING, pageable).map(
                mapper::toResponse);
    }

    public TagSuggestionResponse approve (UUID id, Long userId) {
        User reviewer = userRepository.findById(userId).orElseThrow(
                () -> new UsernameNotFoundException(
                        "user not found"
                ));
        TagSuggestion s = getPendingSuggestion(id);
        if (!s.getCategory().isActive())
            throw new InvalidContentStateException("The suggestion category is inactive.");
        Tag tag = tagRepository.findByNameIgnoreCase(s.getName()).orElse(null);
        if (tag == null) {
            tag = new Tag();
            tag.setName(s.getName());
            tag.setSlug(uniqueTagSlug(s.getName()));
            tag.setActive(true);
            tag.setCategories(new HashSet<>());
        }
        tag.getCategories().add(s.getCategory());
        tag.setActive(true);
        tagRepository.save(tag);
        s.setStatus(TagSuggestionStatus.APPROVED);
        s.setReviewer(reviewer);
        s.setReviewedAt(Instant.now());
        s.setReviewFeedback(null);
        return mapper.toResponse(s);
    }

    public TagSuggestionResponse reject (UUID id, String feedback, Long userId) {
        User reviewer = userRepository.findById(userId).orElseThrow(
                () -> new UsernameNotFoundException(
                        "user not found"
                ));
        if (feedback == null || feedback.isBlank())
            throw new IllegalArgumentException("Rejection feedback is required.");
        TagSuggestion s = getPendingSuggestion(id);
        s.setStatus(TagSuggestionStatus.REJECTED);
        s.setReviewer(reviewer);
        s.setReviewedAt(Instant.now());
        s.setReviewFeedback(feedback);
        return mapper.toResponse(s);
    }

    private TagSuggestion getPendingSuggestion (java.util.UUID id) {
        TagSuggestion s = suggestionRepository.findById(id).orElseThrow(
                () -> new ContentNotFoundException("Tag suggestion not found."));
        if (s.getStatus() != TagSuggestionStatus.PENDING)
            throw new InvalidContentStateException("Tag suggestion has already been reviewed.");
        return s;
    }

    private String uniqueTagSlug (String name) {
        String base = SlugUtils.slugify(name);
        String candidate = base;
        int i = 2;
        while (tagRepository.existsBySlug(candidate)) candidate = base + "-" + i++;
        return candidate;
    }
}
