package com.artemis.market.market.resources;

import com.artemis.market.config.lang.Lang;
import com.artemis.market.config.lang.Message;
import com.artemis.market.database.DatabaseManager;
import com.artemis.market.market.unit.Item;
import com.artemis.market.config.Config;
import com.artemis.market.market.unit.stats.Instant;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.ChatColor;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.List;


public class Category {


    private String identifier;

    private String displayName;

    private String formattedDisplayName;

    private Material material;

    private List<Item> items = new ArrayList<>();

    public Category(String identifier) {
        this.identifier = identifier;

        try {
            Component miniMessageDisplayName = MiniMessage.miniMessage().deserialize(Config.getInstance().getDisplayName(this));
            this.formattedDisplayName = LegacyComponentSerializer.legacySection().serialize(miniMessageDisplayName);
        } catch (NullPointerException exception) {
            formattedDisplayName = identifier;
        }

        this.displayName = ChatColor.stripColor(this.formattedDisplayName);

        if (displayName.equals(formattedDisplayName)) {
            Component defaultMiniMessageName = MiniMessage.miniMessage().deserialize(Lang.get().message(Message.DEFAULT_CATEGORY_FORMAT).replace("[NAME]", displayName));
            formattedDisplayName = LegacyComponentSerializer.legacySection().serialize(defaultMiniMessageName);
        }

        this.material = Config.getInstance().getMaterialOfCategory(this);
    }

    public void addItem(Item item) { items.add(item); }

    public void removeItem(Item item) { items.remove(item); }

    //

    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public void setDisplayMaterial(Material material) { this.material = material; }

    //

    public int getNumberOfItems() { return items.size(); }

    public Item getItemOfIndex(int index) { return items.get(index); }

    public String getIdentifier() { return identifier; }

    public String getDisplayName() { return displayName; }

    public String getFormattedDisplayName() { return formattedDisplayName; }

    public Material getMaterial() { return material; }

    public List<Item> getItems() { return items; }

    public List<String> getItemsIdentifiers() {

        List<String> itemsIdentifiers = new ArrayList<>();

        for (Item item : items)
            itemsIdentifiers.add(item.getIdentifier());

        return itemsIdentifiers;
    }

    public void setItems(List<Item> items) { this.items = items; }

    public double getDayChange() {

        double changes = 0;

        for (Item item : items) {

            Instant firstInstant = DatabaseManager.get().getDatabase().getDayPrices(item).getFirst();

            if (firstInstant.getPrice() != 0 )
                changes += ((item.getPrice().getValue() - firstInstant.getPrice()) / firstInstant.getPrice());
        }
        return changes/items.size();
    }

}
