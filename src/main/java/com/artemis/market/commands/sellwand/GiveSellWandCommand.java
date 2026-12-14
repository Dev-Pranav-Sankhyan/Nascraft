package com.artemis.market.commands.sellwand;

import com.artemis.market.ArtemisMarket;
import com.artemis.market.commands.Command;
import com.artemis.market.config.Config;
import com.artemis.market.config.lang.Lang;
import com.artemis.market.config.lang.Message;
import com.artemis.market.sellwand.Wand;
import com.artemis.market.sellwand.WandsManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.StringUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class GiveSellWandCommand extends Command {

    public GiveSellWandCommand() {
        super(
                "givesellwand",
                new String[]{Config.getInstance().getCommandAlias("givesellwand")},
                "Give a sellwand.",
                "artemismarket.admin"
        );
    }

    @Override
    public void execute(CommandSender sender, String[] args) {

        if (!(sender instanceof Player)) {

            if (args.length != 2) {
                ArtemisMarket.getInstance().getLogger().info(ChatColor.RED  + "Invalid use of command. /givesellwand [sellwand] [player]");
                return;
            } else {

                Player player = Bukkit.getPlayer(args[1]);

                if (player == null) {
                    ArtemisMarket.getInstance().getLogger().info(ChatColor.RED  + "Invalid player.");
                    return;
                }

                Wand wand = WandsManager.getInstance().getWands().get(args[0]);

                if (wand == null) {
                    ArtemisMarket.getInstance().getLogger().info(ChatColor.RED + "No wand recognized with that ID!");
                    return;
                }

                ItemStack wandItemStack = wand.getItemStackOfNewWand();

                NamespacedKey namespacedKey = new NamespacedKey(ArtemisMarket.getInstance(), "identifier");
                ItemMeta meta = wandItemStack.getItemMeta();
                meta.getPersistentDataContainer().set(namespacedKey, PersistentDataType.STRING, UUID.randomUUID().toString());
                wandItemStack.setItemMeta(meta);

                player.getInventory().addItem(wandItemStack);

            }
            return;
        }

        if (!sender.hasPermission("artemismarket.admin")) {
            Lang.get().message((Player) sender, Message.NO_PERMISSION);
            return;
        }

        if (args.length == 1) {

            Wand wand = WandsManager.getInstance().getWands().get(args[0]);

            if (wand == null) {
                sender.sendMessage(ChatColor.RED + "No wand recognized with that ID!");
                return;
            }

            ItemStack wandItemStack = wand.getItemStackOfNewWand();

            NamespacedKey namespacedKey = new NamespacedKey(ArtemisMarket.getInstance(), "identifier");
            ItemMeta meta = wandItemStack.getItemMeta();
            meta.getPersistentDataContainer().set(namespacedKey, PersistentDataType.STRING, UUID.randomUUID().toString());
            wandItemStack.setItemMeta(meta);

            ((Player) sender).getInventory().addItem(wandItemStack);

        } else {
            sender.sendMessage(ChatColor.RED + "Invalid use of command. /givesellwand [Sell Wand ID]");
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        return StringUtil.copyPartialMatches(args[0], WandsManager.getInstance().getWands().keySet(), new ArrayList<>());
    }
}
