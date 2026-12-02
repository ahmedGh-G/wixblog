package com.tech.wixblog.media.service;

import com.tech.wixblog.common.exception.BusinessRuleException;
import com.tech.wixblog.common.exception.ContentConflictException;
import com.tech.wixblog.common.exception.ResourceNotFoundException;
import com.tech.wixblog.media.config.MediaProperties;
import com.tech.wixblog.media.domain.MediaAsset;
import com.tech.wixblog.media.domain.MediaScope;
import com.tech.wixblog.media.domain.MediaType;
import com.tech.wixblog.media.dto.InlineImageUploadResponse;
import com.tech.wixblog.media.dto.MediaUploadResponse;
import com.tech.wixblog.media.repository.MediaAssetRepository;
import com.tech.wixblog.media.validation.ImageValidator;
import com.tech.wixblog.identity.user.domain.User;
import com.tech.wixblog.identity.user.repository.UserRepository;
import com.tech.wixblog.content.repository.StoryRepository;
import com.tech.wixblog.content.repository.StoryEditDraftRepository;
import com.tech.wixblog.identity.user.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MediaService {
    private final MediaStorage mediaStorage;
    private final MediaAssetRepository mediaAssetRepository;
    private final UserRepository userRepository;
    private final StoryRepository storyRepository;
    private final StoryEditDraftRepository storyEditDraftRepository;
    private final UserProfileRepository userProfileRepository;
    private final ImageValidator imageValidator;
    private final MediaProperties mediaProperties;

    @Transactional
    public MediaUploadResponse store (
            MultipartFile file,
            MediaScope scope,
            Long ownerId
                                     ) {
        User owner = requireUser(ownerId);
        ImageValidator.ValidatedImage image = imageValidator.validate(file, scope);
        String storageKey = generateStorageKey(scope, image.extension());
        String publicUrl = buildPublicUrl(storageKey);
        writeFile(storageKey, image.content());
        MediaAsset asset = new MediaAsset(
                storageKey,
                publicUrl,
                scope,
                owner,
                sanitiseOriginalFilename(file.getOriginalFilename()),
                image.contentType(),
                image.sizeBytes(),
                image.width(),
                image.height()
        );
        asset.setMediaType(MediaType.IMAGE);
        try {
            return toResponse(mediaAssetRepository.saveAndFlush(asset));
        } catch (RuntimeException exception) {
            compensate(storageKey, exception);
            throw exception;
        }
    }

    @Transactional
    public InlineImageUploadResponse storeInlineImage (MultipartFile file, Long ownerId) {
        MediaUploadResponse upload = store(file, MediaScope.INLINE_IMAGE, ownerId);
        return InlineImageUploadResponse.forEditorJs(upload);
    }

    @Transactional(readOnly = true)
    public Optional<MediaAsset> resolveOwnedReference (String value, MediaScope scope,
                                                       Long ownerId) {
        if (!StringUtils.hasText(value)) {
            return Optional.empty();
        }
        String candidate = value.trim();
        if (isManagedUrl(candidate)) {
            return mediaAssetRepository.findOwnedActiveByPublicUrl(candidate, ownerId);
        }
        if (!mediaProperties.allowExternalUrls()) {
            throw new BusinessRuleException(
                    "Only images uploaded through this application may be attached."
            );
        }
        return Optional.empty();
    }

    @Transactional(readOnly = true)
    public List<MediaAsset> resolveOwnedReferences (
            List<String> values,
            MediaScope scope,
            Long ownerId
                                                   ) {
        if (values == null || values.isEmpty()) {
            return List.of();
        }
        return mediaAssetRepository.findOwnedActiveByPublicUrlIn(
                        values.stream().distinct().toList(),
                        ownerId
                                                                );
    }

    @Transactional
    public void retireReplacedReference (String currentReference, Long ownerId) {
        if (!StringUtils.hasText(currentReference)) {
            return;
        }
        String candidate = currentReference.trim();
        if (!isManagedUrl(candidate)) {
            return;
        }
        mediaAssetRepository.findOwnedActiveByPublicUrl(candidate, ownerId)
                .ifPresent(this::retireAndDelete);
    }

    @Transactional(readOnly = true)
    public void requireOwnedAsset (UUID assetId, Long ownerId) {
        MediaAsset asset = mediaAssetRepository.findById(assetId)
                .orElseThrow(() -> new BusinessRuleException(
                        "The referenced media asset does not exist."
                ));
        if (asset.isDeleted()) {
            throw new BusinessRuleException(
                    "The referenced media asset has been removed."
            );
        }
        if (!ownerId.equals(asset.getOwner().getId())) {
            throw new BusinessRuleException(
                    "The referenced media asset does not belong to you."
            );
        }
    }

    @Transactional
    public void deleteAsset (UUID assetId, Long ownerId) {
        MediaAsset asset = mediaAssetRepository.findById(assetId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Media asset not found."
                ));
        if (!ownerId.equals(asset.getOwner().getId())) {
            throw new BusinessRuleException(
                    "The referenced media asset does not belong to you."
            );
        }
        if (isReferenced(asset)) {
            throw new ContentConflictException(
                    "This media asset is still referenced and cannot be deleted."
            );
        }
        retireAndDelete(asset);
    }

    @Transactional(readOnly = true)
    public boolean isReferenced (MediaAsset asset) {
        UUID assetId = asset.getId();
        String publicUrl = asset.getPublicUrl();
        if (storyRepository.existsByCoverMediaAssetId(assetId)) {
            return true;
        }
        if (userProfileRepository.existsByAvatarMediaAssetId(assetId)) {
            return true;
        }
        if (storyRepository.existsByContentContainingUrl(publicUrl)) {
            return true;
        }
        if (storyEditDraftRepository.existsByContentContainingUrl(publicUrl)) {
            return true;
        }
        return false;
    }

    @Transactional
    public void retireAndDelete (MediaAsset asset) {
        asset.markDeleted();
        mediaAssetRepository.save(asset);
        try {
            mediaStorage.delete(asset.getStorageKey());
        } catch (IOException exception) {
            log.warn(
                    "Failed to delete media file for key {}. It will be retried by the cleanup sweep.",
                    asset.getStorageKey(),
                    exception
                    );
        }
    }

    @Transactional(readOnly = true)
    public Optional<MediaAsset> findActiveByPublicUrl (String publicUrl) {
        if (!StringUtils.hasText(publicUrl)) {
            return Optional.empty();
        }
        return mediaAssetRepository.findByPublicUrl(publicUrl.trim())
                .filter(asset -> !asset.isDeleted());
    }

    private User requireUser (Long ownerId) {
        return userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found."
                ));
    }

    private String generateStorageKey (MediaScope scope, String extension) {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        String randomName = UUID.randomUUID()
                .toString()
                .replace("-", "");
        return "%s/%d/%02d/%s.%s".formatted(
                scope.getPathSegment(),
                today.getYear(),
                today.getMonthValue(),
                randomName,
                extension
                                           );
    }

    private String buildPublicUrl (String storageKey) {
        String base = mediaProperties.publicBaseUrl();
        String prefix;
        if (StringUtils.hasText(base)) {
            prefix = stripTrailingSlash(base.trim());
        } else {
            prefix = currentContextRoot();
        }
        return prefix + mediaProperties.publicPath() + "/" + storageKey;
    }

    private String currentContextRoot () {
        try {
            String root = ServletUriComponentsBuilder.fromCurrentContextPath()
                    .build()
                    .toUriString();
            return stripTrailingSlash(root);
        } catch (IllegalStateException exception) {
            log.debug("No request bound to this thread; emitting a context-relative media URL.");
            return "";
        }
    }

    private String stripTrailingSlash (String value) {
        String result = value;
        while (result.endsWith("/")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }

    private void writeFile (String storageKey, byte[] content) {
        try {
            mediaStorage.store(storageKey, content);
        } catch (IOException exception) {
            log.error("Failed to write media file at key {}", storageKey, exception);
            throw new BusinessRuleException(
                    "The image could not be stored. Please try again."
            );
        }
    }

    private void compensate (String storageKey, RuntimeException cause) {
        try {
            mediaStorage.delete(storageKey);
        } catch (IOException cleanupFailure) {
            log.warn(
                    "Failed to roll back media file at key {} after a persistence error; "
                            + "the cleanup sweep will remove it.",
                    storageKey,
                    cleanupFailure
                    );
        }
    }

    private boolean isManagedUrl (String value) {
        String marker = mediaProperties.publicPath() + "/";
        return value.contains(marker);
    }

    private String sanitiseOriginalFilename (String originalFilename) {
        if (!StringUtils.hasText(originalFilename)) {
            return null;
        }
        String cleaned = StringUtils.cleanPath(originalFilename.trim());
        int separator = cleaned.lastIndexOf('/');
        if (separator > -1) {
            cleaned = cleaned.substring(separator + 1);
        }
        cleaned = cleaned.replaceAll("[\\p{Cntrl}]", "");
        if (cleaned.isBlank()) {
            return null;
        }
        return cleaned.length() > 255 ? cleaned.substring(0, 255) : cleaned;
    }

    private MediaUploadResponse toResponse (MediaAsset asset) {
        return new MediaUploadResponse(
                asset.getId(),
                asset.getPublicUrl(),
                asset.getStorageKey(),
                asset.getScope(),
                asset.getContentType(),
                asset.getMediaType(),
                asset.getSizeBytes(),
                asset.getWidth(),
                asset.getHeight()
        );
    }
}