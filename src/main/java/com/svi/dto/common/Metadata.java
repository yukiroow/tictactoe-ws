package com.svi.dto.common;

import java.time.Instant;

public class Metadata {
    private Instant timestamp;
    private int totalCount;

    public Metadata(Instant timestamp, int totalCount) {
        this.timestamp = timestamp;
        this.totalCount = totalCount;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }
}
