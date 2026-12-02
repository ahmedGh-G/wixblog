package com.tech.wixblog.social.controller;

import com.tech.wixblog.identity.security.UserDetailsImpl;
import com.tech.wixblog.social.dto.BookmarkResponse;
import com.tech.wixblog.social.service.BookmarkService;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/bookmark")
@RequiredArgsConstructor
public class BookmarkController {
    private final BookmarkService bookmarkService;

    @PutMapping("/story/{storyId}")
    public BookmarkResponse addBookmark (
            @PathVariable UUID storyId,
            @AuthenticationPrincipal UserDetailsImpl userDetails
                                        ) {
        return bookmarkService.addBookmark(
                userDetails.getId(),
                storyId
                                          );
    }

    @DeleteMapping("/story/{storyId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeBookmark (
            @PathVariable UUID storyId,
            @AuthenticationPrincipal UserDetailsImpl userDetails
                               ) {
        bookmarkService.removeBookmark(
                userDetails.getId(),
                storyId
                                      );
    }

    @GetMapping("/me")
    public Page<BookmarkResponse> getMyBookmarks (
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @ParameterObject @PageableDefault(size = 20, sort = "createdAt") Pageable pageable
                                                 ) {
        return bookmarkService.getMyBookmarks(
                userDetails.getId(),
                pageable
                                             );
    }

    @GetMapping("/story/{storyId}")
    public boolean isBookmarked (
            @PathVariable UUID storyId,
            @AuthenticationPrincipal UserDetailsImpl userDetails
                                ) {
        return bookmarkService.isBookmarked(
                userDetails.getId(),
                storyId
                                           );
    }
}