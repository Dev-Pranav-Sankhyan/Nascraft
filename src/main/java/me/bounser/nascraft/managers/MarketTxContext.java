package me.bounser.nascraft.managers;

/**
 * Provenance metadata attached to market economy transactions.
 */
public record MarketTxContext(
        String reason,
        String commodity,
        Long quantity,
        String reference
) {
    public static final MarketTxContext DEFAULT = simple("market-operation");

    public static MarketTxContext simple(String reason) {
        return new MarketTxContext(reason, null, null, null);
    }

    public static MarketTxContext trade(String reason, String commodity, long quantity) {
        return new MarketTxContext(reason, commodity, quantity, null);
    }
}
