package me.bounser.nascraft.managers;

import com.artemis.nations.nation.Nation;
import com.artemis.nations.treasury.TreasuryManager.TreasurySnapshot;
import me.bounser.nascraft.sellwand.WandListener;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ArtemisNationsHookTest {

    public static final class FakeClaims {
        private final Nation owner;
        FakeClaims(Nation owner) { this.owner = owner; }
        public Nation ownerAt(Block block) { return owner; }
    }

    public static final class FakeNations {
        private final Nation nation;
        FakeNations(Nation nation) { this.nation = nation; }
        public Nation of(UUID uuid) { return nation.isMember(uuid) ? nation : null; }
    }

    public static final class FakeTreasury {
        private final List<TreasurySnapshot> snapshots;
        FakeTreasury(List<TreasurySnapshot> snapshots) { this.snapshots = snapshots; }
        public List<TreasurySnapshot> allTreasuries() { return snapshots; }
    }

    public static final class FakePlugin {
        private final FakeClaims claims;
        private final FakeNations nations;
        private final FakeTreasury treasury;

        FakePlugin(FakeClaims claims, FakeNations nations, FakeTreasury treasury) {
            this.claims = claims;
            this.nations = nations;
            this.treasury = treasury;
        }

        public FakeClaims claims() { return claims; }
        public FakeNations nations() { return nations; }
        public FakeTreasury treasury() { return treasury; }
    }

    @AfterEach
    void tearDown() {
        ArtemisNationsHook.reset();
    }

    @Test
    void evaluateComputesSortedValuesAndHandlesUnlistedItems() {
        UUID id = UUID.randomUUID();
        var data = new ArtemisNationsHook.NationTreasuryData(
                id, "Rome", "#DC143C", 4, 6, 12, true,
                Map.of("IRON_INGOT", 100L, "DIAMOND", 10L, "BEDROCK", 5L)
        );

        var evaluated = ArtemisNationsHook.evaluate(data, mat -> switch (mat) {
            case "DIAMOND" -> new ArtemisNationsHook.PriceQuote("diamond", "Diamond", 120.5);
            case "IRON_INGOT" -> new ArtemisNationsHook.PriceQuote("iron_ingot", "Iron Ingot", 4.25);
            default -> null;
        });

        assertEquals(115L, evaluated.totalItems());
        assertEquals(1630.0, evaluated.totalValue(), 1e-6);
        assertEquals(3, evaluated.items().size());
        assertEquals("DIAMOND", evaluated.items().get(0).material());
        assertEquals(1205.0, evaluated.items().get(0).totalValue(), 1e-6);
        assertEquals("IRON_INGOT", evaluated.items().get(1).material());
        assertEquals(425.0, evaluated.items().get(1).totalValue(), 1e-6);
        assertEquals("BEDROCK", evaluated.items().get(2).material());
        assertEquals(0.0, evaluated.items().get(2).totalValue(), 1e-6);
        assertNull(evaluated.items().get(2).itemId());
    }

    @Test
    void bindPluginReadsForeignTerritoryBadgesAndTreasuries() {
        UUID nationId = UUID.randomUUID();
        UUID memberId = UUID.randomUUID();
        UUID outsiderId = UUID.randomUUID();

        Nation rome = new Nation(nationId, "Rome", 0xDC143C, 5, memberId);
        TreasurySnapshot snap = new TreasurySnapshot(nationId, "Rome", 0xDC143C, 5, 4, 10, false, Map.of("DIAMOND", 16L));
        FakePlugin plugin = new FakePlugin(
                new FakeClaims(rome),
                new FakeNations(rome),
                new FakeTreasury(List.of(snap))
        );

        assertTrue(ArtemisNationsHook.bindPlugin(plugin, getClass().getClassLoader()));
        ArtemisNationsHook hook = ArtemisNationsHook.get();
        assertNotNull(hook);

        Player member = Mockito.mock(Player.class);
        Mockito.when(member.getUniqueId()).thenReturn(memberId);
        Player outsider = Mockito.mock(Player.class);
        Mockito.when(outsider.getUniqueId()).thenReturn(outsiderId);
        Block block = Mockito.mock(Block.class);

        assertFalse(hook.isForeignTerritory(member, block));
        assertTrue(hook.isForeignTerritory(outsider, block));

        ArtemisNationsHook.NationBadge badge = hook.nationOf(memberId);
        assertNotNull(badge);
        assertEquals("Rome", badge.name());
        assertEquals("#DC143C", badge.hexColor());
        assertEquals(5, badge.level());
        assertNull(hook.nationOf(outsiderId));

        List<ArtemisNationsHook.NationTreasuryData> treasuries = hook.allTreasuries();
        assertEquals(1, treasuries.size());
        assertEquals("Rome", treasuries.get(0).nationName());
        assertEquals(16L, treasuries.get(0).items().get("DIAMOND"));
    }

    @Test
    void sellableContainerDetectionCoversSupportedContainers() {
        assertTrue(WandListener.isSellableContainer(Material.CHEST));
        assertTrue(WandListener.isSellableContainer(Material.TRAPPED_CHEST));
        assertTrue(WandListener.isSellableContainer(Material.BARREL));
        assertFalse(WandListener.isSellableContainer(Material.STONE));
        assertFalse(WandListener.isSellableContainer(Material.SHULKER_BOX));
        assertFalse(WandListener.isSellableContainer(null));
    }
}
