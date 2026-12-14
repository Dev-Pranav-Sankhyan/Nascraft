package com.artemis.market.commands.admin.artemismarket;

import com.artemis.market.ArtemisMarket;
import com.artemis.market.commands.Command;
import com.artemis.market.commands.admin.marketeditor.overview.MarketEditorManager;
import com.artemis.market.config.Config;
import com.artemis.market.config.lang.Lang;
import com.artemis.market.config.lang.Message;
import com.artemis.market.database.BaseDatabase;
import com.artemis.market.database.Database;
import com.artemis.market.database.DatabaseManager;
import com.artemis.market.database.DatabaseMigrator;
import com.artemis.market.database.mysql.MySQL;
import com.artemis.market.database.mysql.MysqlDialect;
import com.artemis.market.database.sqlite.SqliteDatabase;
import com.artemis.market.scheduler.FoliaScheduler;
import com.artemis.market.formatter.Formatter;
import com.artemis.market.formatter.Style;
import com.artemis.market.managers.DebtManager;
import com.artemis.market.managers.currencies.CurrenciesManager;
import com.artemis.market.managers.currencies.Currency;
import com.artemis.market.market.MarketManager;
import com.artemis.market.market.unit.Item;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.util.StringUtil;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;

public class ArtemisMarketCommand extends Command {

    private final List<String> arguments = Arrays.asList("reload", "edit", "stop", "resume", "info", "save", "logs", "forgivedebt", "migrate");

    private final List<String> tradesArguments = Arrays.asList("<player nick or uuid>", "<item>", "global");

    public ArtemisMarketCommand() {
        super(
                "artemismarket",
                new String[]{Config.getInstance().getCommandAlias("artemismarket")},
                "Admin command",
                "artemismarket.admin"
                );
    }

    @Override
    public void execute(CommandSender sender, String[] args) {

        if (sender instanceof Player && !sender.hasPermission("artemismarket.admin")) {
            Lang.get().message((Player) sender, Message.NO_PERMISSION);
            return;
        }

        String syntaxError = ChatColor.DARK_PURPLE + "[AM] " +ChatColor.RED + "Wrong syntax. Available arguments: \n";

        for (String argument : arguments.subList(0, arguments.size()-2))
            syntaxError += argument + " | ";

        syntaxError += arguments.get(arguments.size() - 1);

        if (args.length == 0) {
            sender.sendMessage(syntaxError);
            return;
        }

        switch(args[0].toLowerCase()){

            case "save":
                DatabaseManager.get().getDatabase().saveEverything();
                sender.sendMessage(ChatColor.DARK_PURPLE + "[AM] " + ChatColor.GRAY + "Data saved.");
                break;

            case "logs":

                if (args.length != 2) {
                    sender.sendMessage(ChatColor.DARK_PURPLE + "[AM] " +ChatColor.RED + "Wrong syntax. Available arguments for /artemismarket logs: global, <item>, <player nick or uuid>");
                    return;
                }

                if (!(sender instanceof Player)) {
                    sender.sendMessage(ChatColor.DARK_PURPLE + "[AM] " +ChatColor.RED + "That command can only be used in-game.");
                    return;
                }

                Player playerLog = (Player) sender;

                if (args[1].equalsIgnoreCase("global")) {

                    playerLog.setMetadata("ArtemisMarketLogInventory", new FixedMetadataValue(ArtemisMarket.getInstance(),"global"));
                    playerLog.setMetadata("ArtemisMarketLogInventoryPage", new FixedMetadataValue(ArtemisMarket.getInstance(), 0));
                    ArtemisMarketLogListener.createTradePage(playerLog, null, null);

                } else {

                    Item item = MarketManager.getInstance().getItem(args[1].toLowerCase());

                    if (item != null) {
                        playerLog.setMetadata("ArtemisMarketLogInventory", new FixedMetadataValue(ArtemisMarket.getInstance(), "item-" + item.getIdentifier()));
                        playerLog.setMetadata("ArtemisMarketLogInventoryPage", new FixedMetadataValue(ArtemisMarket.getInstance(), 0));
                        ArtemisMarketLogListener.createTradePage(playerLog, item, null);
                    } else {
                        Player player = Bukkit.getPlayer(args[1]);

                        if (player == null) {

                            if (isValidUUID(args[1])) {

                                playerLog.setMetadata("ArtemisMarketLogInventory", new FixedMetadataValue(ArtemisMarket.getInstance(), "uuid-" + args[1]));
                                playerLog.setMetadata("ArtemisMarketLogInventoryPage", new FixedMetadataValue(ArtemisMarket.getInstance(), 0));
                                ArtemisMarketLogListener.createTradePage(playerLog, null, UUID.fromString(args[1]));
                                break;
                            }

                            sender.sendMessage(ChatColor.DARK_PURPLE + "[AM] " +ChatColor.RED + "Argument not identified.");
                            return;
                        } else {

                            playerLog.setMetadata("ArtemisMarketLogInventory", new FixedMetadataValue(ArtemisMarket.getInstance(), "uuid-" + player.getUniqueId()));
                            playerLog.setMetadata("ArtemisMarketLogInventoryPage", new FixedMetadataValue(ArtemisMarket.getInstance(), 0));
                            ArtemisMarketLogListener.createTradePage(playerLog, null, player.getUniqueId());

                        }
                    }
                }
                break;

            case "info":

                Currency currency = CurrenciesManager.getInstance().getDefaultCurrency();

                String msg = "\n<color:#9985ff>● All time inflation: <color:#57ffa0>" + Formatter.roundToDecimals(MarketManager.getInstance().getConsumerPriceIndex()-100, 3) + "%</color>\n\n"
                        + "● All outstanding debt: " + Formatter.format(currency, DatabaseManager.get().getDatabase().getAllOutstandingDebt(), Style.ROUND_BASIC) + " (" + DatabaseManager.get().getDatabase().getUUIDAndDebt().keySet().size()  + " debtors)\n"
                        + "● All interests collected: " + Formatter.format(currency, DatabaseManager.get().getDatabase().getAllInterestsPaid(), Style.ROUND_BASIC) + "\n\n"
                        + "● All taxes collected: " + Formatter.format(currency, Math.abs(DatabaseManager.get().getDatabase().getAllTaxesCollected()), Style.ROUND_BASIC) + "</color>\n";

                Lang.get().message((Player) sender, msg);

                break;

            case "stop":
                if(MarketManager.getInstance().getActive()) {
                    MarketManager.getInstance().stop();
                    sender.sendMessage(ChatColor.DARK_PURPLE + "[AM] " + ChatColor.GRAY + "Shop stopped. Resume it with /artemismarket resume.");
                } else {
                    sender.sendMessage(ChatColor.DARK_PURPLE + "[AM] " + ChatColor.GRAY + "Shop is already stopped!");
                }
                break;

            case "resume":
                if(!MarketManager.getInstance().getActive()) {
                    MarketManager.getInstance().resume();
                    sender.sendMessage(ChatColor.DARK_PURPLE + "[AM] " + ChatColor.GRAY + "Shop resumed.");
                } else {
                    sender.sendMessage(ChatColor.DARK_PURPLE + "[AM] " + ChatColor.GRAY + "Shop is already active!");
                }
                break;

            case "reload":
                sender.sendMessage(ChatColor.DARK_PURPLE + "[AM] " + ChatColor.GRAY + "Reloading...");

                Config.getInstance().reload();

                Lang.get().reload();

                if (com.artemis.market.economy.EconomyEngine.get() != null)
                    com.artemis.market.economy.EconomyEngine.get().reload();

                sender.sendMessage(ChatColor.DARK_PURPLE + "[AM] " + ChatColor.GRAY + "Lang reloaded. Using: " + Config.getInstance().getSelectedLanguage());

                sender.sendMessage(ChatColor.DARK_PURPLE + "[AM] " + ChatColor.GRAY + "Reloaded! " +
                        MarketManager.getInstance().getAllItems().size() + " items (" +
                        MarketManager.getInstance().getAllParentItems().size() + " parents and " + (MarketManager.getInstance().getAllItems().size() - MarketManager.getInstance().getAllParentItems().size()) +
                        " childs) within " + Config.getInstance().getCategories().size() + " categories.");

                break;

            case "edit":

                if (sender instanceof Player) { MarketEditorManager.getInstance().startEditing((Player) sender); }
                else ArtemisMarket.getInstance().getLogger().info(ChatColor.RED  + "Command not available through console.");
                break;

            case "forgivedebt":

                if (args.length != 3) {
                    sender.sendMessage(ChatColor.DARK_PURPLE + "[AM] " + ChatColor.RED  + "Wrong usage. /artemismarket forgivedebt <player name> <all/amount>");
                    break;
                }

                Player player = Bukkit.getPlayer(args[1]);

                if (player == null) {
                    sender.sendMessage(ChatColor.DARK_PURPLE + "[AM] " + ChatColor.RED  + "Player not found");
                    break;
                }

                if (args[2] == null || args[2].isEmpty()) {
                    sender.sendMessage(ChatColor.DARK_PURPLE + "[AM] " + ChatColor.RED  + "Invalid amount");
                    break;
                }

                double debt = 0;
                double playerDebt = DebtManager.getInstance().getDebtOfPlayer(player.getUniqueId());

                try {
                    debt = Double.parseDouble(args[2]);
                } catch (NumberFormatException e) {
                    if (args[2].equalsIgnoreCase("all")) {
                        debt = playerDebt;
                    } else {
                        sender.sendMessage(ChatColor.DARK_PURPLE + "[AM] " + ChatColor.RED  + "Invalid amount");
                    }
                }

                DebtManager.getInstance().decreaseDebt(player.getUniqueId(), debt);
                String msgDebt = "\n<color:#9985ff>You have forgiven: " + Formatter.format(CurrenciesManager.getInstance().getDefaultCurrency(), debt, Style.ROUND_BASIC) + " of debt for the player <b>" + player.getName() +"</b>.\n"
                        + "The player has now a debt of " + Formatter.format(CurrenciesManager.getInstance().getDefaultCurrency(), DebtManager.getInstance().getDebtOfPlayer(player.getUniqueId()), Style.ROUND_BASIC) + "\n";

                Lang.get().message((Player) sender, msgDebt);

                break;

            case "migrate":
                handleMigrate(sender, args);
                break;

            default:
                sender.sendMessage(syntaxError);
        }
    }

    private void handleMigrate(CommandSender sender, String[] args) {

        String prefix = ChatColor.DARK_PURPLE + "[AM] ";

        if (args.length != 2 || !args[1].equalsIgnoreCase("mysql")) {
            sender.sendMessage(prefix + ChatColor.RED + "Usage: /artemismarket migrate mysql - copies the current SQLite database into the MySQL configured in config.yml.");
            return;
        }

        Database current = DatabaseManager.get().getDatabase();
        if (!(current instanceof SqliteDatabase)) {
            sender.sendMessage(prefix + ChatColor.RED + "Migration source must be SQLite (current database.type is not SQLite).");
            return;
        }

        sender.sendMessage(prefix + ChatColor.GRAY + "Migrating SQLite -> MySQL in the background. Tip: run /artemismarket stop first for a clean copy. Watch the console for progress.");

        final BaseDatabase source = (BaseDatabase) current;
        FoliaScheduler.runAsync(ArtemisMarket.getInstance(), () -> {
            Config c = Config.getInstance();
            MySQL target = new MySQL(c.getHost(), c.getPort(), c.getDatabase(), c.getUser(), c.getPassword());
            try {
                target.connect(); // builds the MySQL schema
                int rows;
                try (Connection s = source.getConnection(); Connection d = target.getConnection()) {
                    d.setAutoCommit(false);
                    rows = DatabaseMigrator.copyAll(s, d, new MysqlDialect());
                    d.commit();
                }
                ArtemisMarket.getInstance().getLogger().info("[Migrate] Done - " + rows + " row(s) copied to MySQL. Set database.type: MySQL and restart.");
            } catch (Exception e) {
                ArtemisMarket.getInstance().getLogger().log(Level.WARNING, "[Migrate] Failed: " + e.getMessage(), e);
            } finally {
                target.close();
            }
        });
    }

    public static boolean isValidUUID(String uuidString) {
        try {
            UUID uuid = UUID.fromString(uuidString);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        if (args.length > 1) {
            if (args[0].equalsIgnoreCase("logs"))
                return StringUtil.copyPartialMatches(args[1], tradesArguments, new ArrayList<>());

            if (args[0].equalsIgnoreCase("forgivedebt")) {

                if (args.length == 3) {

                    Player player = Bukkit.getPlayer(args[1]);

                    if (player == null) return Arrays.asList("Invalid player");

                    return Arrays.asList("all", String.valueOf(Formatter.roundToDecimals(DebtManager.getInstance().getDebtOfPlayer(player.getUniqueId()), CurrenciesManager.getInstance().getDefaultCurrency().getDecimalPrecission())));

                } else {

                    List<String> playerNames = new ArrayList<>();

                    for (Player player : Bukkit.getOnlinePlayers()) {
                        playerNames.add(player.getName());
                    }

                    return StringUtil.copyPartialMatches(args[1], playerNames, new ArrayList<>());
                }
            }
        }

        return StringUtil.copyPartialMatches(args[0], arguments, new ArrayList<>());
    }
}
