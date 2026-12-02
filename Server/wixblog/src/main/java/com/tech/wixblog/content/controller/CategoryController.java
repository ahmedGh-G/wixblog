package com.tech.wixblog.content.controller;

import com.tech.wixblog.content.dto.CategoryRequest;
import com.tech.wixblog.content.dto.CategoryResponse;
import com.tech.wixblog.content.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/category")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService service;

    @GetMapping
    public List<CategoryResponse> getActive () {
        return service.getActive();
    }

    @GetMapping("/{id}")
    public CategoryResponse get (@PathVariable UUID id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    /*@PreAuthorize("hasRole('ADMIN')")*/
    public CategoryResponse create (@Valid @RequestBody CategoryRequest request) {
        return service.create(request);
    }

    @PatchMapping("/{id}")
    /*@PreAuthorize("hasRole('ADMIN')")*/
    public CategoryResponse update (@PathVariable UUID id,
                                    @Valid @RequestBody CategoryRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    /*@PreAuthorize("hasRole('ADMIN')")*/
    public void delete (@PathVariable UUID id) {
        service.delete(id);
    }
}
