package com.artemis.economy;

import java.util.UUID;

public record EconomyMutation(
        Kind kind,
        UUID actor,
        UUID counterparty,
        long amountCents,
        long feeCents,
        long actorBalanceAfterCents,
        Long counterpartyBalanceAfterCents,
        long cashCirculationDeltaCents,
        long timestampMs,
        TxContext context
) {
    public enum Kind {
        DEPOSIT,
        WITHDRAW,
        CASH_WITHDRAW,
        CASH_DEPOSIT,
        SALE,
        SALE_REVERSAL
    }
}
