package com.artemis.market.commands.alert;

import com.artemis.market.ArtemisMarket;
import com.artemis.market.commands.Command;
import com.artemis.market.config.Config;
import com.artemis.market.config.lang.Lang;
import com.artemis.market.config.lang.Message;
import com.artemis.market.discord.alerts.DiscordAlerts;
import com.artemis.market.discord.linking.LinkManager;
import com.artemis.market.market.MarketManager;
import com.artemis.market.market.unit.Item;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class SetAlertCommand extends Command {

    public SetAlertCommand() {
        super(
                "setalert",
                new String[]{Config.getInstance().getCommandAlias("setalerts")},
                "Set up new alerts",
                "artemismarket.alert"
        );
    }
    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            ArtemisMarket.getInstance().getLogger().info(ChatColor.RED  + "Command not available through console."); return;
        }

        Player player = ((Player) sender).getPlayer();

        if (!player.hasPermission("artemismarket.alert")) {
            Lang.get().message((Player) sender, Message.NO_PERMISSION); return;
        }

        if (args.length != 2) {
            Lang.get().message(player, Message.ALERT_INVALID_USE); return;
        }

        String userID = LinkManager.getInstance().getUserDiscordID(player.getUniqueId());
        if (userID == null) {
            Lang.get().message(player, Message.ALERT_NOT_LINKED); return;
        }

        if (DiscordAlerts.getInstance().getAlerts().get(userID) != null &&
                DiscordAlerts.getInstance().getAlerts().get(userID).keySet().contains(args[1])) {

            Lang.get().message(player, Message.ALERT_IN_WATCHLIST); return;
        }

        String floatRegex = "[-+]?[0-9]*\\.?[0-9]+([eE][-+]?[0-9]+)?";

        if (!args[1].matches(floatRegex)) {
            Lang.get().message(player, Message.ALERT_INVALID_PRICE); return;        }

        Item item = MarketManager.getInstance().getItem(args[0]);

        if (item == null) {
            Lang.get().message(player, Message.ALERT_NOT_RECOGNIZED); return;
        }

        DiscordAlerts.getInstance().setAlert(userID, args[0], Float.parseFloat(args[1]));

        Lang.get().message(player, Message.ALERT_SETUP);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        return null;
    }
}
