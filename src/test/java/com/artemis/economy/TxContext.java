package com.artemis.economy;

public record TxContext(
        String source,
        String reason,
        String observation,
        String commodity,
        Long quantity,
        String reference
) {}
