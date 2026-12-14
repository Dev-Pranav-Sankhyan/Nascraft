package com.artemis.market.commands.portfolio;

import com.artemis.market.ArtemisMarket;
import com.artemis.market.commands.Command;
import com.artemis.market.config.Config;
import com.artemis.market.config.lang.Lang;
import com.artemis.market.config.lang.Message;
import com.artemis.market.inventorygui.Portfolio.PortfolioInventory;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.metadata.FixedMetadataValue;

import java.util.List;

public class PortfolioCommand extends Command {

    public PortfolioCommand() {
        super(
                "portfolio",
                new String[]{Config.getInstance().getCommandAlias("portfolio")},
                "Artemis Market portfolio",
                "artemismarket.portfolio"
        );
    }

    @Override
    public void execute(CommandSender sender, String[] args) {

        if (!(sender instanceof Player)) return;

        Player player = (Player) sender;

        Component title = MiniMessage.miniMessage().deserialize(Lang.get().message(Message.PORTFOLIO_TITLE));

        Inventory inventory = Bukkit.createInventory(player, 45, LegacyComponentSerializer.legacySection().serialize(title));
        player.openInventory(inventory);
        player.setMetadata("ArtemisMarketPortfolio", new FixedMetadataValue(ArtemisMarket.getInstance(),true));

        PortfolioInventory.getInstance().updatePortfolioInventory(player);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        return List.of();
    }

}
