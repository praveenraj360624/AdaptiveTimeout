package com.example.adaptivetimeout.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@ConfigurationProperties(prefix = "adaptive-timeout")
public class AdaptiveTimeoutRegistry {

    private Map<String, TimeoutProfile> profiles = new HashMap<>();

    public static class TimeoutProfile {
        private long overallBudgetMillis;
        private long minThresholdMillis;
        private List<String> downstreams;

        public long getOverallBudgetMillis() { return overallBudgetMillis; }
        public void setOverallBudgetMillis(long overallBudgetMillis) { this.overallBudgetMillis = overallBudgetMillis; }

        public long getMinThresholdMillis() { return minThresholdMillis; }
        public void setMinThresholdMillis(long minThresholdMillis) { this.minThresholdMillis = minThresholdMillis; }

        public List<String> getDownstreams() { return downstreams; }
        public void setDownstreams(List<String> downstreams) { this.downstreams = downstreams; }
    }

    public Map<String, TimeoutProfile> getProfiles() { return profiles; }
    public void setProfiles(Map<String, TimeoutProfile> profiles) { this.profiles = profiles; }

    public TimeoutProfile getProfile(String qualifier) {
        return profiles.get(qualifier);
    }
}