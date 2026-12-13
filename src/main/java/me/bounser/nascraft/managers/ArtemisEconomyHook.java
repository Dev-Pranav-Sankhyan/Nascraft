package me.bounser.nascraft.managers;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.Server;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Runtime reflection bridge to ArtemisEconomy ({@code ArtMoney}) so ArtemisMarket can
 * transact in exact cents with full {@code TxContext} provenance without a compile-time dependency.
 */
public final class ArtemisEconomyHook {

    public record SupplySnapshot(
            Map<UUID, Long> accountCents,
            long cashNotesCents,
            long totalAccountsCents,
            long totalSupplyCents
    ) {}

    public record ExternalMutation(
            String kind,
            long amountCents,
            long feeCents,
            String source,
            String reason
    ) {}

    private static volatile ArtemisEconomyHook instance;

    private final Object artMoney;
    private final Method amountMethod;
    private final Method depositCentsMethod;
    private final Method withdrawCentsMethod;
    private final Method snapshotBalancesMethod;
    private final Method addListenerMethod;
    private final Method removeListenerMethod;
    private final Constructor<?> txContextCtor;

    private final Method mutationKindMethod;
    private final Method mutationAmountCentsMethod;
    private final Method mutationFeeCentsMethod;
    private final Method mutationContextMethod;
    private final Method contextSourceMethod;
    private final Method contextReasonMethod;

    private final Method snapAccountCentsMethod;
    private final Method snapCashNotesCentsMethod;
    private final Method snapTotalAccountsCentsMethod;
    private final Method snapTotalSupplyCentsMethod;

    private ArtemisEconomyHook(Object artMoney, ClassLoader cl) throws ReflectiveOperationException {
        this.artMoney = Objects.requireNonNull(artMoney, "artMoney");
        Class<?> artMoneyClass = artMoney.getClass();
        Class<?> txContextClass = Class.forName("com.artemis.economy.TxContext", false, cl);
        Class<?> mutationClass = Class.forName("com.artemis.economy.EconomyMutation", false, cl);
        Class<?> snapshotClass = Class.forName("com.artemis.economy.BalanceSnapshot", false, cl);

        this.amountMethod = artMoneyClass.getMethod("amount", OfflinePlayer.class);
        this.depositCentsMethod = artMoneyClass.getMethod("depositCents", UUID.class, long.class, txContextClass);
        this.withdrawCentsMethod = artMoneyClass.getMethod("withdrawCents", UUID.class, long.class, txContextClass);
        this.snapshotBalancesMethod = artMoneyClass.getMethod("snapshotBalances");
        this.addListenerMethod = artMoneyClass.getMethod("addListener", Consumer.class);
        this.removeListenerMethod = artMoneyClass.getMethod("removeListener", Consumer.class);
        this.txContextCtor = txContextClass.getConstructor(
                String.class, String.class, String.class, String.class, Long.class, String.class
        );

        this.mutationKindMethod = mutationClass.getMethod("kind");
        this.mutationAmountCentsMethod = mutationClass.getMethod("amountCents");
        this.mutationFeeCentsMethod = mutationClass.getMethod("feeCents");
        this.mutationContextMethod = mutationClass.getMethod("context");
        this.contextSourceMethod = txContextClass.getMethod("source");
        this.contextReasonMethod = txContextClass.getMethod("reason");

        this.snapAccountCentsMethod = snapshotClass.getMethod("accountCents");
        this.snapCashNotesCentsMethod = snapshotClass.getMethod("cashNotesCents");
        this.snapTotalAccountsCentsMethod = snapshotClass.getMethod("totalAccountsCents");
        this.snapTotalSupplyCentsMethod = snapshotClass.getMethod("totalSupplyCents");
    }

    /**
     * Initializes the hook from the Bukkit server's plugin manager if {@code ArtemisEconomy} is enabled.
     */
    public static boolean init(Server server) {
        if (server == null) {
            instance = null;
            return false;
        }
        Plugin plugin = server.getPluginManager().getPlugin("ArtemisEconomy");
        if (plugin == null || !plugin.isEnabled()) {
            instance = null;
            return false;
        }
        try {
            Method moneyMethod = plugin.getClass().getMethod("money");
            Object artMoney = moneyMethod.invoke(plugin);
            if (artMoney == null) {
                instance = null;
                return false;
            }
            return bindMoneyObject(artMoney, plugin.getClass().getClassLoader());
        } catch (ReflectiveOperationException e) {
            instance = null;
            return false;
        }
    }

    /**
     * Binds directly to an {@code ArtMoney} (or compatible test double) instance.
     */
    public static boolean bindMoneyObject(Object artMoney, ClassLoader cl) {
        if (artMoney == null) {
            instance = null;
            return false;
        }
        try {
            ClassLoader loader = cl != null ? cl : artMoney.getClass().getClassLoader();
            instance = new ArtemisEconomyHook(artMoney, loader);
            return true;
        } catch (ReflectiveOperationException e) {
            instance = null;
            return false;
        }
    }

    public static ArtemisEconomyHook get() {
        return instance;
    }

    public static boolean isAvailable() {
        return instance != null;
    }

    public static void reset() {
        instance = null;
    }

    public static long toCents(double amount) {
        if (!Double.isFinite(amount) || amount < 0) return -1L;
        try {
            return BigDecimal.valueOf(amount)
                    .setScale(2, RoundingMode.HALF_UP)
                    .movePointRight(2)
                    .longValueExact();
        } catch (ArithmeticException e) {
            return -1L;
        }
    }

    public static double roundTwoDecimals(double amount) {
        if (!Double.isFinite(amount)) return 0.0;
        return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    public double getBalance(OfflinePlayer player) {
        if (player == null) return 0.0;
        try {
            return ((Number) amountMethod.invoke(artMoney, player)).doubleValue();
        } catch (ReflectiveOperationException e) {
            return 0.0;
        }
    }

    public boolean withdraw(OfflinePlayer player, double amount, MarketTxContext ctx) {
        return transact(player, amount, ctx, false);
    }

    public boolean deposit(OfflinePlayer player, double amount, MarketTxContext ctx) {
        return transact(player, amount, ctx, true);
    }

    private boolean transact(OfflinePlayer player, double amount, MarketTxContext ctx, boolean deposit) {
        if (player == null) return false;
        long cents = toCents(amount);
        if (cents < 0) return false;
        if (cents == 0) return true;
        MarketTxContext safeCtx = ctx != null ? ctx : MarketTxContext.DEFAULT;
        try {
            Object txCtx = txContextCtor.newInstance(
                    "artemis-market",
                    safeCtx.reason(),
                    "direct",
                    safeCtx.commodity(),
                    safeCtx.quantity(),
                    safeCtx.reference()
            );
            Method method = deposit ? depositCentsMethod : withdrawCentsMethod;
            return Boolean.TRUE.equals(method.invoke(artMoney, player.getUniqueId(), cents, txCtx));
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    public SupplySnapshot snapshotBalances() {
        try {
            Object snap = snapshotBalancesMethod.invoke(artMoney);
            if (snap == null) return null;
            Map<UUID, Long> accounts = (Map<UUID, Long>) snapAccountCentsMethod.invoke(snap);
            long cashNotes = ((Number) snapCashNotesCentsMethod.invoke(snap)).longValue();
            long totalAccounts = ((Number) snapTotalAccountsCentsMethod.invoke(snap)).longValue();
            long totalSupply = ((Number) snapTotalSupplyCentsMethod.invoke(snap)).longValue();
            return new SupplySnapshot(accounts, cashNotes, totalAccounts, totalSupply);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    public AutoCloseable addExternalMutationListener(Consumer<ExternalMutation> listener) {
        Objects.requireNonNull(listener, "listener");
        Consumer<Object> rawListener = mutation -> {
            if (mutation == null) return;
            try {
                Object ctx = mutationContextMethod.invoke(mutation);
                String source = ctx == null ? "unknown" : String.valueOf(contextSourceMethod.invoke(ctx));
                if ("artemis-market".equals(source)) return;
                String reason = ctx == null ? "unattributed" : String.valueOf(contextReasonMethod.invoke(ctx));
                Object kindObj = mutationKindMethod.invoke(mutation);
                String kind = kindObj == null ? "UNKNOWN" : kindObj.toString();
                long amountCents = ((Number) mutationAmountCentsMethod.invoke(mutation)).longValue();
                long feeCents = ((Number) mutationFeeCentsMethod.invoke(mutation)).longValue();
                listener.accept(new ExternalMutation(kind, amountCents, feeCents, source, reason));
            } catch (ReflectiveOperationException ignored) {
            }
        };
        try {
            addListenerMethod.invoke(artMoney, rawListener);
            return () -> {
                try {
                    removeListenerMethod.invoke(artMoney, rawListener);
                } catch (ReflectiveOperationException ignored) {
                }
            };
        } catch (ReflectiveOperationException e) {
            return () -> {};
        }
    }

    /**
     * Returns {@code true} if the given stack is an ArtemisEconomy paper cash note.
     */
    public static boolean isCashNote(ItemStack stack) {
        if (stack == null || stack.getType() != Material.PAPER) return false;
        try {
            if (!stack.hasItemMeta()) return false;
            var meta = stack.getItemMeta();
            if (meta == null) return false;
            return meta.getPersistentDataContainer().has(
                    new NamespacedKey("artemiseconomy", "cash_batch"),
                    PersistentDataType.STRING
            );
        } catch (Throwable ignored) {
            return false;
        }
    }
}
