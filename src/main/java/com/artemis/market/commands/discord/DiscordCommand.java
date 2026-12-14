package com.artemis.market.commands.discord;

import com.artemis.market.ArtemisMarket;
import com.artemis.market.commands.Command;
import com.artemis.market.config.Config;
import com.artemis.market.config.lang.Lang;
import com.artemis.market.config.lang.Message;
import com.artemis.market.discord.DiscordBot;
import com.artemis.market.discord.linking.LinkManager;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class DiscordCommand extends Command {

    public DiscordCommand() {
        super(
                "discord",
                new String[]{Config.getInstance().getCommandAlias("discord")},
                "Discord options",
                "artemismarket.discord"
        );
    }

    @Override
    public void execute(CommandSender sender, String[] args) {

        if (!(sender instanceof Player)) {
            ArtemisMarket.getInstance().getLogger().info(ChatColor.RED  + "Command not available through console."); return;
        }

        Player player = ((Player) sender).getPlayer();

        if (!player.hasPermission("artemismarket.discord")) {
            Lang.get().message((Player) sender, Message.NO_PERMISSION); return;
        }

        if (LinkManager.getInstance().getUserDiscordID(player.getUniqueId()) == null) {
            Lang.get().message(player, Message.DISCORDCMD_NOT_LINKED);
            return;
        }

        if (args.length == 0) {
            DiscordBot.getInstance().getJDA().retrieveUserById(LinkManager.getInstance().getUserDiscordID(player.getUniqueId()))
                    .queue(user -> Lang.get().message(player, Message.DISCORDCMD_LINKED, "[USER]", user.getName()));
            return;
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        return null;
    }
}
