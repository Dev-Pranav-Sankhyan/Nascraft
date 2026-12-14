package com.artemis.market.commands.alert;

import com.artemis.market.ArtemisMarket;
import com.artemis.market.commands.Command;
import com.artemis.market.config.Config;
import com.artemis.market.config.lang.Lang;
import com.artemis.market.config.lang.Message;
import com.artemis.market.discord.alerts.DiscordAlerts;
import com.artemis.market.discord.linking.LinkManager;
import com.artemis.market.market.unit.Item;
import com.artemis.market.formatter.Formatter;
import com.artemis.market.formatter.Style;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class AlertsCommand extends Command {

    public AlertsCommand() {
        super(
                "alerts",
                new String[]{Config.getInstance().getCommandAlias("alerts")},
                "Check your alerts",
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

        if (args.length > 0) { Lang.get().message(player, Message.ALERT_INVALID_USE); }

        String userID = LinkManager.getInstance().getUserDiscordID(player.getUniqueId());

        if (userID == null) {
            Lang.get().message(player, Message.ALERT_NOT_LINKED); return;
        }

        if (DiscordAlerts.getInstance().getAlerts().get(userID) == null || DiscordAlerts.getInstance().getAlerts().get(userID).size() == 0) {
            Lang.get().message(player, Message.ALERTS_EMPTY); return;
        }

        String alerts = Lang.get().message(Message.ALERTS_HEADER);

        for (Item item : DiscordAlerts.getInstance().getAlerts().get(userID).keySet())
            alerts = alerts + Lang.get().message(Message.ALERTS_LIST_SEGMENT, Formatter.format(item.getCurrency(), Math.abs(DiscordAlerts.getInstance().getAlerts().get(userID).get(item)), Style.ROUND_BASIC), "0", item.getName());

        Lang.get().message(player, alerts);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        return null;
    }
}
