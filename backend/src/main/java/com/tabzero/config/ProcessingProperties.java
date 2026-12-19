package com.tabzero.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Background-processing tuning bound from {@code tabzero.processing.*}. */
@ConfigurationProperties(prefix = "tabzero.processing")
public class ProcessingProperties {

    private Duration pollInterval = Duration.ofSeconds(5);
    private int batchSize = 5;
    private int maxAttempts = 5;
    private Duration lockTimeout = Duration.ofMinutes(2);

    public Duration getPollInterval() {
        return pollInterval;
    }

    public void setPollInterval(Duration pollInterval) {
        this.pollInterval = pollInterval;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public void setBatchSize(int batchSize) {
        this.batchSize = batchSize;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public void setMaxAttempts(int maxAttempts) {
        this.maxAttempts = maxAttempts;
    }

    public Duration getLockTimeout() {
        return lockTimeout;
    }

    public void setLockTimeout(Duration lockTimeout) {
        this.lockTimeout = lockTimeout;
    }
}
