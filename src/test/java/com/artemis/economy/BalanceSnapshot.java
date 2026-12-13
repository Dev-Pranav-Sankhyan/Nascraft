package com.artemis.economy;

import java.util.Map;
import java.util.UUID;

public record BalanceSnapshot(
        Map<UUID, Long> accountCents,
        long cashNotesCents,
        long capturedAtMs
) {
    public long totalAccountsCents() {
        long sum = 0L;
        for (long v : accountCents.values()) sum += v;
        return sum;
    }

    public long totalSupplyCents() {
        return totalAccountsCents() + cashNotesCents;
    }
}
