package com.tech.wixblog.content.controller;

import com.tech.wixblog.content.dto.TagRequest;
import com.tech.wixblog.content.dto.TagResponse;
import com.tech.wixblog.content.service.TagService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/tag")
@RequiredArgsConstructor
public class TagController {
    private final TagService service;

    @GetMapping
    public List<TagResponse> active () {
        return service.getActive();
    }

   /* @GetMapping("/search")
    public Page<TagResponse> search (@RequestParam(required = false) String q,@ParameterObject @PageableDefault(size = 20, sort = "createdAt",
                                                                            direction = Sort.Direction.ASC) Pageable pageable) {
        return service.search(q, pageable);
    }*/

    @GetMapping("/category/{categoryId}")
    public Page<TagResponse> byCategory (@PathVariable UUID categoryId, @ParameterObject
    @PageableDefault(size = 20, sort = "createdAt",
                     direction = Sort.Direction.ASC) Pageable pageable) {
        return service.getByCategory(categoryId, pageable);
    }

    @GetMapping("/{id}")
    public TagResponse get (@PathVariable UUID id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    /*@PreAuthorize("hasRole('ADMIN')")*/
    public TagResponse create (@Valid @RequestBody TagRequest request) {
        return service.create(request);
    }

    @PatchMapping("/{id}")
    /*@PreAuthorize("hasRole('ADMIN')")*/
    public TagResponse update (@PathVariable UUID id, @Valid @RequestBody TagRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    /*@PreAuthorize("hasRole('ADMIN')")*/
    public void delete (@PathVariable UUID id) {
        service.delete(id);
    }
}
