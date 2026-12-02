package com.tech.wixblog.media.domain;

/**
 * The kind of content a media asset carries.
 * <p>
 * Persisted, because the type is a property of the bytes rather than of the upload
 * that produced them: an avatar upload and a story cover upload can both produce an
 * image, and the rendered page does not care which scope created it.
 */
public enum MediaType {
    IMAGE,
    VIDEO,
    AUDIO,
    DOCUMENT
}