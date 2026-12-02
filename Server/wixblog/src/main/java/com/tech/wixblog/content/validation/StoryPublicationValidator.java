package com.tech.wixblog.content.validation;

import com.fasterxml.jackson.databind.JsonNode;
import com.tech.wixblog.common.exception.BusinessRuleException;
import com.tech.wixblog.content.domain.Story;
import com.tech.wixblog.content.domain.StoryEditDraft;
import org.springframework.stereotype.Component;

/**
 * Decides whether a story is ready to leave draft.
 * <p>
 * The rules are about the document, not about the row: a story whose content is
 * the empty JSON object, or an object with an empty {@code blocks} array, is not
 * publishable even though it satisfies {@code content IS NOT NULL}.
 * <p>
 * This runs before the status transition rather than inside the entity, because the
 * message has to reach the author as a readable explanation and the entity has no
 * way to phrase one.
 */
@Component
public class StoryPublicationValidator {

    private static final int MIN_TITLE_LENGTH = 3;

    /**
     * Validates a story that is about to be submitted for review.
     */
    public void validate (Story story) {
        requireTitle(story.getTitle());
        requireContent(story.getContent());
        if (story.getCategory() == null) {
            throw new BusinessRuleException(
                    "A category is required before a story can be submitted."
            );
        }
        if (story.getCoverMediaAssetId() == null) {
            throw new BusinessRuleException(
                    "A cover image is required before a story can be submitted."
            );
        }
    }

    /**
     * Validates an edit working copy that is about to be submitted for review.
     */
    public void validateDraft (StoryEditDraft draft) {
        requireTitle(draft.getTitle());
        requireContent(draft.getContent());
        if (draft.getCategory() == null) {
            throw new BusinessRuleException(
                    "A category is required before an edit can be submitted."
            );
        }
        if (draft.getCoverMediaAssetId() == null) {
            throw new BusinessRuleException(
                    "A cover image is required before an edit can be submitted."
            );
        }
    }

    private void requireTitle (String title) {
        if (title == null || title.trim().length() < MIN_TITLE_LENGTH) {
            throw new BusinessRuleException(
                    "A story title of at least " + MIN_TITLE_LENGTH
                            + " characters is required."
            );
        }
    }

    /**
     * Whether the document carries anything an editor.js reader would render.
     * <p>
     * A document with no {@code blocks} member, or with an empty one, has nothing
     * to publish. A document whose blocks are all empty paragraphs is caught here
     * too, which is what an author gets when they add a block and delete its text.
     */
    private void requireContent (JsonNode content) {
        if (content == null || content.isNull()) {
            throw new BusinessRuleException(
                    "A story must have content before it can be submitted."
            );
        }
        JsonNode blocks = content.get("blocks");
        if (blocks == null || !blocks.isArray() || blocks.isEmpty()) {
            throw new BusinessRuleException(
                    "A story must have at least one content block before it can be "
                            + "submitted."
            );
        }
        boolean hasText = false;
        for (JsonNode block : blocks) {
            if (blockHasText(block)) {
                hasText = true;
                break;
            }
        }
        if (!hasText) {
            throw new BusinessRuleException(
                    "A story must have some text before it can be submitted."
            );
        }
    }

    /**
     * Whether an editor.js block carries renderable text.
     * <p>
     * An image or a divider counts as content even though it has no text, which is
     * why the block type is consulted as well as {@code data.text}.
     */
    private boolean blockHasText (JsonNode block) {
        if (block == null || !block.isObject()) {
            return false;
        }
        String type = block.path("type").asText("");
        JsonNode data = block.get("data");
        if (data != null && data.isObject()) {
            JsonNode text = data.get("text");
            if (text != null && text.isTextual() && !text.asText().isBlank()) {
                return true;
            }
        }
        return switch (type) {
            case "image", "embed", "table", "delimiter", "raw", "attaches" -> true;
            default -> false;
        };
    }
}