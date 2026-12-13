package com.artemis.nations.treasury;

import java.util.Map;
import java.util.UUID;

public final class TreasuryManager {
    public record TreasurySnapshot(
            UUID nationId,
            String nationName,
            int color,
            int level,
            int members,
            int claims,
            boolean underRaid,
            Map<String, Long> items
    ) {}
}
