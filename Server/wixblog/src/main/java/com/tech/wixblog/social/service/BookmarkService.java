package com.tech.wixblog.social.service;

import com.tech.wixblog.social.domain.Bookmark;
import com.tech.wixblog.social.dto.BookmarkResponse;
import com.tech.wixblog.social.mapper.BookmarkMapper;
import com.tech.wixblog.social.repository.BookmarkRepository;
import com.tech.wixblog.content.domain.Story;
import com.tech.wixblog.content.repository.StoryRepository;
import com.tech.wixblog.identity.user.domain.User;
import com.tech.wixblog.identity.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookmarkService {
    private final BookmarkRepository bookmarkRepository;
    private final UserRepository userRepository;
    private final StoryRepository storyRepository;
    private final BookmarkMapper bookmarkMapper;

    @Transactional
    public BookmarkResponse addBookmark (
            Long currentUserId,
            UUID storyId
                                        ) {
        return bookmarkRepository
                .findByUser_IdAndStory_Id(currentUserId, storyId)
                .map(bookmarkMapper::toResponse)
                .orElseGet(() -> createBookmark(currentUserId, storyId));
    }

    @Transactional
    public void removeBookmark (
            Long currentUserId,
            UUID storyId
                               ) {
        bookmarkRepository.deleteByUser_IdAndStory_Id(
                currentUserId,
                storyId
                                                    );
    }

    public Page<BookmarkResponse> getMyBookmarks (
            Long currentUserId,
            Pageable pageable
                                                 ) {
        return bookmarkRepository
                .findAllByUser_IdOrderByCreatedAtDesc(
                        currentUserId,
                        pageable
                                                     )
                .map(bookmarkMapper::toResponse);
    }

    public boolean isBookmarked (
            Long currentUserId,
            UUID storyId
                                ) {
        return bookmarkRepository.existsByUser_IdAndStory_Id(
                currentUserId,
                storyId
                                                           );
    }

    private BookmarkResponse createBookmark (
            Long currentUserId,
            UUID storyId
                                            ) {
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() ->
                                     new EntityNotFoundException("User not found.")
                            );
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() ->
                                     new EntityNotFoundException("Story not found.")
                            );
        Bookmark bookmark = new Bookmark(user, story);
        return bookmarkMapper.toResponse(
                bookmarkRepository.save(bookmark)
                                        );
    }
}