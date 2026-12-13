package me.bounser.nascraft.api.events;

import me.bounser.nascraft.market.unit.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.UUID;

public class TransactionCompletedEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID playerUuid;
    private final Player player;
    private final Item item;
    private final float amount;
    private final double price;
    private final Action action;

    public TransactionCompletedEvent(Player player, Item item, float amount, Action action, double price) {
        this(player != null ? player.getUniqueId() : null, player, item, amount, action, price);
    }

    public TransactionCompletedEvent(UUID playerUuid, Player player, Item item, float amount, Action action, double price) {
        this.playerUuid = playerUuid != null ? playerUuid : (player != null ? player.getUniqueId() : null);
        this.player = player;
        this.item = item;
        this.amount = amount;
        this.action = action;
        this.price = price;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public UUID getPlayerUuid() {
        return playerUuid;
    }

    public Player getPlayer() {
        return player;
    }

    public Item getItem() {
        return item;
    }

    public float getAmount() {
        return amount;
    }

    public Action getAction() {
        return action;
    }

    public double getPrice() { return price; }

}
