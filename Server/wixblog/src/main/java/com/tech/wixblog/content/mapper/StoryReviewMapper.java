package com.tech.wixblog.content.mapper;

import com.tech.wixblog.content.domain.StoryReview;
import com.tech.wixblog.content.dto.StoryReviewResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface StoryReviewMapper {

    /**
     * Maps a review to its response.
     * <p>
     * {@code reviewerUsername} is taken from the snapshot rather than from the
     * association, because the association is cleared when the reviewer's account is
     * deleted and the record of who decided should outlive it.
     */
    @Mapping(target = "reviewerId", source = "reviewer.id")
    @Mapping(
            target = "reviewerUsername",
            expression = "java(review.displayReviewerUsername())"
    )
    StoryReviewResponse toResponse (StoryReview review);
}