package me.bounser.nascraft.api.events;

import me.bounser.nascraft.economy.MacroSnapshot;
import me.bounser.nascraft.economy.PolicyState;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * Fired when {@code EconomyEngine} completes a macro policy tick.
 */
public class EconomyPolicyTickEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final MacroSnapshot snapshot;
    private final PolicyState state;

    public EconomyPolicyTickEvent(MacroSnapshot snapshot, PolicyState state) {
        super(!Bukkit.isPrimaryThread());
        this.snapshot = snapshot;
        this.state = state;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public long getTimestamp() { return snapshot.timestamp(); }
    public double getCpi() { return snapshot.cpi(); }
    public double getInflation() { return snapshot.inflation(); }
    public double getGdp() { return snapshot.gdp(); }
    public double getRealGdp() { return snapshot.realGdp(); }
    public double getMoneySupply() { return snapshot.moneySupply(); }
    public double getVelocity() { return snapshot.velocity(); }
    public double getTreasury() { return snapshot.treasury(); }
    public double getGini() { return snapshot.gini(); }
    public double getDebt() { return snapshot.outstandingDebt(); }
    public double getPolicyRate() { return state.policyRate; }
    public double getPriceLevel() { return state.priceLevel; }
    public double getTaxScale() { return state.taxScale; }
    public double getLiquidity() { return state.liquidity; }
    public double getUbiPerCapita() { return state.ubiPerCapita; }
}
