package com.tech.wixblog.content.service;

import com.tech.wixblog.content.domain.Category;
import com.tech.wixblog.content.dto.CategoryRequest;
import com.tech.wixblog.content.dto.CategoryResponse;
import com.tech.wixblog.content.mapper.CategoryMapper;
import com.tech.wixblog.content.repository.CategoryRepository;
import com.tech.wixblog.common.exception.ContentConflictException;
import com.tech.wixblog.common.exception.ContentNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    public CategoryResponse create (CategoryRequest request) {
        String slug = uniqueSlug(request.slug(), request.name(), null);
        if (categoryRepository.existsByNameIgnoreCase(request.name()))
            throw new ContentConflictException("A category with this name already exists.");
        Category c = categoryMapper.toEntity(request);
        c.setSlug(slug);
        return categoryMapper.toResponse(categoryRepository.save(c));
    }

    public CategoryResponse update (UUID id, CategoryRequest request) {
        Category c = categoryRepository.findById(id).orElseThrow(
                () -> new ContentNotFoundException("Category not found."));
        boolean nameChanged = !c.getName().equalsIgnoreCase(request.name());
        if (nameChanged && categoryRepository.existsByNameIgnoreCase(request.name()))
            throw new ContentConflictException("A category with this name already exists.");
        c.setName(request.name().trim());
        if (request.slug() != null && !request.slug().isBlank())
            c.setSlug(uniqueSlug(request.slug(), request.name(), id));
        else if (nameChanged) c.setSlug(uniqueSlug(null, request.name(), id));
        c.setDescription(request.description());
        if (request.active() != null) c.setActive(request.active());
        return categoryMapper.toResponse(c);
    }

    @Transactional(readOnly = true)
    public CategoryResponse getById (UUID id) {
        return categoryMapper.toResponse(categoryRepository.findById(id).orElseThrow(
                () -> new ContentNotFoundException("Category not found.")));
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getActive () {
        return categoryRepository.findAllByActiveTrue().stream().map(
                categoryMapper::toResponse).toList();
    }

    public void delete (UUID id) {
        Category c = categoryRepository.findById(id).orElseThrow(
                () -> new ContentNotFoundException("Category not found."));
        try {
            categoryRepository.delete(c);
            categoryRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ContentConflictException(
                    "This category is referenced by stories, tags, or suggestions and cannot be deleted.");
        }
    }

    private String uniqueSlug (String requested, String name, UUID currentId) {
        String base = SlugUtils.slugify(
                requested == null || requested.isBlank() ? name : requested);
        if (base.isBlank()) throw new IllegalArgumentException("Category slug cannot be empty.");
        String candidate = base;
        int i = 2;
        while (currentId == null ? categoryRepository.existsBySlug(
                candidate) : categoryRepository.existsBySlugAndIdNot(candidate, currentId))
            candidate = base + "-" + i++;
        return candidate;
    }
}
