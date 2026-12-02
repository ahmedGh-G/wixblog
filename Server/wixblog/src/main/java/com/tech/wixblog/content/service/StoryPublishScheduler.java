package com.tech.wixblog.content.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/**
 * Publishes stories whose scheduled time has arrived.
 * <p>
 * The sweep asks for the due ids and then publishes them one at a time, so that a
 * single bad story does not stop the rest of the batch. Each publication runs in its
 * own transaction.
 * <p>
 * This is a separate component from {@link StoryCommandService} on purpose: calling
 * the per-story method from inside the service would be a self-invocation, which
 * Spring does not intercept, and every story would end up sharing one transaction.
 */
@Component
@RequiredArgsConstructor
public class StoryPublishScheduler {
    private static final Logger log = LoggerFactory.getLogger(StoryPublishScheduler.class);

    private final StoryCommandService commandService;

    /**
     * Runs every minute.
     * <p>
     * A fixed delay rather than a cron expression: the sweep is cheap (one indexed
     * query) and a fixed delay keeps it from overlapping with a slow previous run.
     */
    @Scheduled(fixedDelayString = "${app.content.publish.interval-ms:60000}",
               initialDelayString = "${app.content.publish.initial-delay-ms:30000}")
    public void publishDueStories () {
        List<UUID> due;
        try {
            due = commandService.findDueStoryIds();
        } catch (RuntimeException exception) {
            log.warn("Could not read the stories due for publication", exception);
            return;
        }
        if (due.isEmpty()) {
            return;
        }
        int published = 0;
        for (UUID storyId : due) {
            try {
                if (commandService.publishOne(storyId)) {
                    published++;
                }
            } catch (RuntimeException exception) {
                /*
                 * One story failing is not a reason to abandon the sweep, and the
                 * story stays scheduled so the next sweep tries it again.
                 */
                log.warn("Could not publish scheduled story {}", storyId, exception);
            }
        }
        if (published > 0) {
            log.info("Published {} scheduled {}", published,
                     published == 1 ? "story" : "stories");
        }
    }
}