package com.tech.wixblog.content.service;

import com.tech.wixblog.content.domain.Category;
import com.tech.wixblog.content.domain.Tag;
import com.tech.wixblog.content.dto.TagRequest;
import com.tech.wixblog.content.dto.TagResponse;
import com.tech.wixblog.content.mapper.TagMapper;
import com.tech.wixblog.content.repository.CategoryRepository;
import com.tech.wixblog.content.repository.StoryEditDraftRepository;
import com.tech.wixblog.content.repository.StoryRepository;
import com.tech.wixblog.content.repository.TagRepository;
import com.tech.wixblog.common.exception.ContentConflictException;
import com.tech.wixblog.common.exception.ContentNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class TagService {
    private final TagRepository tagRepository;
    private final CategoryRepository categoryRepository;
    private final TagMapper tagMapper;
    private final StoryRepository storyRepository;
    private final StoryEditDraftRepository editDraftRepository;

    public TagResponse create (TagRequest request) {
        if (tagRepository.existsByNameIgnoreCase(request.name()))
            throw new ContentConflictException("A tag with this name already exists.");
        Tag tag = tagMapper.toEntity(request);
        tag.setSlug(uniqueSlug(request.slug(), request.name(), null));
        tag.setCategories(resolveCategories(request.categoryIds()));
        return tagMapper.toResponse(tagRepository.save(tag));
    }

    public TagResponse update (UUID id, TagRequest request) {
        Tag tag = tagRepository.findById(id).orElseThrow(
                () -> new ContentNotFoundException("Tag not found."));
        boolean nameChanged = !tag.getName().equalsIgnoreCase(request.name());
        if (nameChanged && tagRepository.existsByNameIgnoreCase(request.name()))
            throw new ContentConflictException("A tag with this name already exists.");
        tag.setName(request.name().trim());
        if (request.slug() != null && !request.slug().isBlank())
            tag.setSlug(uniqueSlug(request.slug(), request.name(), id));
        else if (nameChanged) tag.setSlug(uniqueSlug(null, request.name(), id));
        Set<Category> updatedCategories = resolveCategories(request.categoryIds());
        Set<UUID> updatedCategoryIds = updatedCategories.stream().map(Category::getId).collect(
                java.util.stream.Collectors.toSet());
        for (Category existingCategory : tag.getCategories()) {
            if (!updatedCategoryIds.contains(existingCategory.getId())
                    && (storyRepository.existsByTags_IdAndCategory_Id(id, existingCategory.getId())
                    || editDraftRepository.existsByTags_IdAndCategory_Id(id,
                                                                         existingCategory.getId()))) {
                throw new ContentConflictException(
                        "Cannot remove category '" + existingCategory.getName()
                                + "' from this tag while stories or edit drafts use the tag with that category.");
            }
        }
        tag.setActive(request.active() == null ? tag.isActive() : request.active());
        tag.setCategories(updatedCategories);
        return tagMapper.toResponse(tag);
    }

    @Transactional(readOnly = true)
    public TagResponse get (UUID id) {
        return tagMapper.toResponse(tagRepository.findById(id).orElseThrow(
                () -> new ContentNotFoundException("Tag not found.")));
    }

    @Transactional(readOnly = true)
    public List<TagResponse> getActive () {
        return tagRepository.findAllByActiveTrue().stream().map(tagMapper::toResponse).toList();
    }

    /* @Transactional(readOnly = true)
     public Page<TagResponse> search (String query, Pageable pageable) {
         if (query == null || query.isBlank())
             return tagRepository.findAllByActiveTrue(pageable).map(tagMapper::toResponse);
         return tagRepository.findAllByNameContainingIgnoreCaseAndActiveTrue(query.trim(),
                                                                             pageable).map(
                 tagMapper::toResponse);
     }
 */
    @Transactional(readOnly = true)
    public Page<TagResponse> getByCategory (UUID categoryId, Pageable pageable) {
        if (!categoryRepository.existsById(categoryId))
            throw new ContentNotFoundException("Category not found.");
        return tagRepository.findAllByCategories_IdAndActiveTrue(categoryId, pageable).map(
                tagMapper::toResponse);
    }

    public void delete (UUID id) {
        Tag tag = tagRepository.findById(id).orElseThrow(
                () -> new ContentNotFoundException("Tag not found."));
        try {
            tagRepository.delete(tag);
            tagRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ContentConflictException(
                    "This tag is referenced by stories or edit drafts and cannot be deleted.");
        }
    }

    private Set<Category> resolveCategories (Set<UUID> ids) {
        if (ids == null || ids.isEmpty()) throw new IllegalArgumentException(
                "A tag must be associated with at least one category.");
        List<Category> found = categoryRepository.findAllById(ids);
        if (found.size() != ids.size())
            throw new ContentNotFoundException("One or more categories were not found.");
        if (found.stream().anyMatch(c -> !c.isActive()))
            throw new IllegalArgumentException("Inactive categories cannot be assigned to a tag.");
        return new HashSet<>(found);
    }

    private String uniqueSlug (String requested, String name, UUID currentId) {
        String base = SlugUtils.slugify(
                requested == null || requested.isBlank() ? name : requested);
        if (base.isBlank()) throw new IllegalArgumentException("Tag slug cannot be empty.");
        String candidate = base;
        int i = 2;
        while (currentId == null ? tagRepository.existsBySlug(
                candidate) : tagRepository.existsBySlugAndIdNot(candidate, currentId))
            candidate = base + "-" + i++;
        return candidate;
    }
}
