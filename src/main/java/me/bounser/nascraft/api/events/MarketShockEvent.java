package me.bounser.nascraft.api.events;

import me.bounser.nascraft.economy.Shock;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * Fired when {@code EconomyEngine} starts a supply or demand shock.
 */
public class MarketShockEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final String shockId;
    private final String kind;
    private final String category;
    private final double logImpact;
    private final long startMs;
    private final long endMs;

    public MarketShockEvent(Shock shock) {
        super(!Bukkit.isPrimaryThread());
        this.shockId = shock.id();
        this.kind = shock.kind().name();
        this.category = shock.category();
        this.logImpact = shock.logImpact();
        this.startMs = shock.start();
        this.endMs = shock.end();
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public String getShockId() { return shockId; }
    public String getKind() { return kind; }
    public String getCategory() { return category; }
    public double getLogImpact() { return logImpact; }
    public long getStartMs() { return startMs; }
    public long getEndMs() { return endMs; }
}
