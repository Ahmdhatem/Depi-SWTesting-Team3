package com.graduation.automation.utils;

import com.graduation.automation.config.TestConfig;

/** Optional fixed pause between UI steps for demos and debugging. Disabled by default. */
public final class SlowMotion {

    private SlowMotion() {
    }

    public static void pauseBetweenSteps() {
        if (!TestConfig.isSlowMotionEnabled()) {
            return;
        }
        try {
            Thread.sleep(TestConfig.slowMotionDelay().toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
