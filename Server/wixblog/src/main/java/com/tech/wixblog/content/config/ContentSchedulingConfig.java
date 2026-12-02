package com.tech.wixblog.content.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Enables the scheduler only when the scheduled-publication sweep is switched on.
 * <p>
 * The same opt-in shape as {@code MediaSchedulingConfig}: {@code @EnableScheduling}
 * is application-wide, so it is not switched on by an opt-in background job unless
 * the operator has asked for it.
 * <p>
 * Turned off by default because a single-instance sweep is wrong in a clustered
 * deployment: with more than one instance, every instance would publish the same
 * stories. The {@code publishOne} guard keeps that safe (the second instance sees a
 * story that is no longer scheduled and skips it), but the wasted work is real.
 */
@Configuration
@ConditionalOnProperty(
        prefix = "app.content.publish",
        name = "enabled",
        havingValue = "true"
                            )
@EnableScheduling
public class ContentSchedulingConfig {
}