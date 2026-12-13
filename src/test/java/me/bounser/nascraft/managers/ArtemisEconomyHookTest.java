package me.bounser.nascraft.managers;

import com.artemis.economy.BalanceSnapshot;
import com.artemis.economy.EconomyMutation;
import com.artemis.economy.TxContext;
import org.bukkit.OfflinePlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

class ArtemisEconomyHookTest {

    public static final class FakeArtMoney {
        private final Map<UUID, Long> balances = new java.util.HashMap<>();
        private final List<Consumer<EconomyMutation>> listeners = new CopyOnWriteArrayList<>();
        private long cashNotesCents = 500L;
        private TxContext lastContext;

        public double amount(OfflinePlayer player) {
            return balances.getOrDefault(player.getUniqueId(), 0L) / 100.0;
        }

        public boolean depositCents(UUID player, long cents, TxContext ctx) {
            lastContext = ctx;
            long updated = balances.getOrDefault(player, 0L) + cents;
            balances.put(player, updated);
            emit(new EconomyMutation(EconomyMutation.Kind.DEPOSIT, player, null, cents, 0L, updated, null, 0L, System.currentTimeMillis(), ctx));
            return true;
        }

        public boolean withdrawCents(UUID player, long cents, TxContext ctx) {
            lastContext = ctx;
            long current = balances.getOrDefault(player, 0L);
            if (cents > current) return false;
            long updated = current - cents;
            balances.put(player, updated);
            emit(new EconomyMutation(EconomyMutation.Kind.WITHDRAW, player, null, cents, 0L, updated, null, 0L, System.currentTimeMillis(), ctx));
            return true;
        }

        public BalanceSnapshot snapshotBalances() {
            return new BalanceSnapshot(Map.copyOf(balances), cashNotesCents, System.currentTimeMillis());
        }

        public void addListener(Consumer<EconomyMutation> listener) {
            listeners.add(listener);
        }

        public void removeListener(Consumer<EconomyMutation> listener) {
            listeners.remove(listener);
        }

        void emit(EconomyMutation mutation) {
            for (var listener : listeners) {
                listener.accept(mutation);
            }
        }
    }

    @AfterEach
    void tearDown() {
        ArtemisEconomyHook.reset();
    }

    @Test
    void toCentsAndRoundingHandleFloatingPointArtifacts() {
        assertEquals(1235L, ArtemisEconomyHook.toCents(12.345));
        assertEquals(2000L, ArtemisEconomyHook.toCents(19.999999999999996));
        assertEquals(0L, ArtemisEconomyHook.toCents(0.0));
        assertEquals(-1L, ArtemisEconomyHook.toCents(-0.01));
        assertEquals(-1L, ArtemisEconomyHook.toCents(Double.NaN));
        assertEquals(-1L, ArtemisEconomyHook.toCents(Double.POSITIVE_INFINITY));

        assertEquals(12.35, ArtemisEconomyHook.roundTwoDecimals(12.345));
        assertEquals(20.0, ArtemisEconomyHook.roundTwoDecimals(19.999999999999996));
        assertEquals(0.0, ArtemisEconomyHook.roundTwoDecimals(Double.NaN));
    }

    @Test
    void hookTransactsWithTxContextSnapshotsAndFiltersExternalMutations() throws Exception {
        FakeArtMoney fake = new FakeArtMoney();
        assertTrue(ArtemisEconomyHook.bindMoneyObject(fake, getClass().getClassLoader()));
        ArtemisEconomyHook hook = ArtemisEconomyHook.get();
        assertNotNull(hook);

        UUID playerId = UUID.randomUUID();
        OfflinePlayer player = Mockito.mock(OfflinePlayer.class);
        Mockito.when(player.getUniqueId()).thenReturn(playerId);

        List<ArtemisEconomyHook.ExternalMutation> external = new ArrayList<>();
        try (AutoCloseable sub = hook.addExternalMutationListener(external::add)) {
            assertTrue(hook.deposit(player, 100.126, MarketTxContext.trade("market-sell", "DIAMOND", 4)));
            assertEquals("artemis-market", fake.lastContext.source());
            assertEquals("market-sell", fake.lastContext.reason());
            assertEquals("direct", fake.lastContext.observation());
            assertEquals("DIAMOND", fake.lastContext.commodity());
            assertEquals(4L, fake.lastContext.quantity());
            assertEquals(100.13, hook.getBalance(player), 1e-6);

            assertTrue(hook.withdraw(player, 40.004, MarketTxContext.trade("market-buy", "EMERALD", 2)));
            assertEquals(60.13, hook.getBalance(player), 1e-6);
            assertFalse(hook.withdraw(player, 999.0, MarketTxContext.simple("market-buy")));

            // Market-originated mutations must be filtered out from external listener
            assertTrue(external.isEmpty());

            // External mutations from artemis-nations / artemis-bot-hire must be forwarded
            fake.withdrawCents(playerId, 500L, new TxContext("artemis-nations", "claim-chunk", "direct", null, null, null));
            assertEquals(1, external.size());
            assertEquals("WITHDRAW", external.get(0).kind());
            assertEquals(500L, external.get(0).amountCents());
            assertEquals("artemis-nations", external.get(0).source());
        }

        ArtemisEconomyHook.SupplySnapshot snap = hook.snapshotBalances();
        assertNotNull(snap);
        assertEquals(5513L, snap.totalAccountsCents());
        assertEquals(500L, snap.cashNotesCents());
        assertEquals(6013L, snap.totalSupplyCents());
    }
}
