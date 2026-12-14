package com.artemis.market.managers;

import com.artemis.market.ArtemisMarket;
import com.artemis.market.database.DatabaseManager;
import com.artemis.market.managers.currencies.Currency;
import com.artemis.market.scheduler.FoliaScheduler;
import me.clip.placeholderapi.PlaceholderAPI;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

public class MoneyManager {

    private static MoneyManager instance;

    private Economy economy;
    public static MoneyManager getInstance() { return instance == null ? instance = new MoneyManager() : instance; }

    private MoneyManager() {
        economy = ArtemisMarket.getEconomy();
    }

    public boolean withdraw(OfflinePlayer player, Currency currency, double amount, double taxRate) {
        return withdraw(player, currency, amount, taxRate, MarketTxContext.DEFAULT);
    }

    public boolean withdraw(OfflinePlayer player, Currency currency, double amount, double taxRate, MarketTxContext ctx) {
        double rounded = ArtemisEconomyHook.roundTwoDecimals(amount);
        switch (currency.getCurrencyType()) {

            case VAULT: {
                boolean ok;
                if (ArtemisEconomyHook.isAvailable()) {
                    ok = ArtemisEconomyHook.get().withdraw(player, rounded, ctx);
                } else if (economy != null) {
                    EconomyResponse resp = economy.withdrawPlayer(player, rounded);
                    ok = resp != null && resp.transactionSuccess();
                } else {
                    return false;
                }
                if (!ok) return false;

                if (taxRate == 0)
                    DatabaseManager.get().getDatabase().addTransaction(rounded, 0);
                else
                    DatabaseManager.get().getDatabase().addTransaction(rounded, rounded * taxRate);

                return true;
            }

            case CUSTOM: {
                String command = currency.getWithdrawCommand()
                        .replace("[USER-NAME]", player.getName())
                        .replace("[AMOUNT]", String.valueOf((int) rounded));

                String finalCommand = command;
                FoliaScheduler.runGlobal(ArtemisMarket.getInstance(), () ->
                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), finalCommand));
                return true;
            }

            default:
                return false;
        }
    }

    public boolean simpleWithdraw(OfflinePlayer player, Currency currency, double amount) {
        return simpleWithdraw(player, currency, amount, MarketTxContext.DEFAULT);
    }

    public boolean simpleWithdraw(OfflinePlayer player, Currency currency, double amount, MarketTxContext ctx) {
        double rounded = ArtemisEconomyHook.roundTwoDecimals(amount);
        switch (currency.getCurrencyType()) {

            case VAULT: {
                if (ArtemisEconomyHook.isAvailable()) {
                    return ArtemisEconomyHook.get().withdraw(player, rounded, ctx);
                }
                if (economy != null) {
                    EconomyResponse resp = economy.withdrawPlayer(player, rounded);
                    return resp != null && resp.transactionSuccess();
                }
                return false;
            }

            case CUSTOM: {
                String command = currency.getWithdrawCommand()
                        .replace("[USER-NAME]", player.getName())
                        .replace("[AMOUNT]", String.valueOf((int) rounded));

                String finalCommand = command;
                FoliaScheduler.runGlobal(ArtemisMarket.getInstance(), () ->
                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), finalCommand));
                return true;
            }

            default:
                return false;
        }
    }

    public boolean deposit(OfflinePlayer player, Currency currency, double amount, double taxRate) {
        return deposit(player, currency, amount, taxRate, MarketTxContext.DEFAULT);
    }

    public boolean deposit(OfflinePlayer player, Currency currency, double amount, double taxRate, MarketTxContext ctx) {
        double rounded = ArtemisEconomyHook.roundTwoDecimals(amount);
        switch (currency.getCurrencyType()) {

            case VAULT: {
                boolean ok;
                if (ArtemisEconomyHook.isAvailable()) {
                    ok = ArtemisEconomyHook.get().deposit(player, rounded, ctx);
                } else if (economy != null) {
                    EconomyResponse resp = economy.depositPlayer(player, rounded);
                    ok = resp != null && resp.transactionSuccess();
                } else {
                    return false;
                }
                if (!ok) return false;

                if (taxRate == 0)
                    DatabaseManager.get().getDatabase().addTransaction(-rounded, 0);
                else
                    DatabaseManager.get().getDatabase().addTransaction(-rounded, Math.abs(rounded - rounded * taxRate));

                return true;
            }

            case CUSTOM: {
                String command = currency.getDepositCommand()
                        .replace("[USER-NAME]", player.getName())
                        .replace("[AMOUNT]", String.valueOf((int) rounded));

                String finalCommand = command;
                FoliaScheduler.runGlobal(ArtemisMarket.getInstance(), () ->
                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), finalCommand));
                return true;
            }

            default:
                return false;
        }
    }

    public boolean simpleDeposit(OfflinePlayer player, Currency currency, double amount) {
        return simpleDeposit(player, currency, amount, MarketTxContext.DEFAULT);
    }

    public boolean simpleDeposit(OfflinePlayer player, Currency currency, double amount, MarketTxContext ctx) {
        double rounded = ArtemisEconomyHook.roundTwoDecimals(amount);
        switch (currency.getCurrencyType()) {

            case VAULT: {
                if (ArtemisEconomyHook.isAvailable()) {
                    return ArtemisEconomyHook.get().deposit(player, rounded, ctx);
                }
                if (economy != null) {
                    EconomyResponse resp = economy.depositPlayer(player, rounded);
                    return resp != null && resp.transactionSuccess();
                }
                return false;
            }

            case CUSTOM: {
                String command = currency.getDepositCommand()
                        .replace("[USER-NAME]", player.getName())
                        .replace("[AMOUNT]", String.valueOf((int) rounded));

                String finalCommand = command;
                FoliaScheduler.runGlobal(ArtemisMarket.getInstance(), () ->
                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), finalCommand));
                return true;
            }

            default:
                return false;
        }
    }

    public boolean hasEnoughMoney(OfflinePlayer player, Currency currency, double quantity) {
        double rounded = ArtemisEconomyHook.roundTwoDecimals(quantity);
        switch (currency.getCurrencyType()) {

            case VAULT:
                if (ArtemisEconomyHook.isAvailable()) {
                    return ArtemisEconomyHook.get().getBalance(player) >= rounded;
                }
                return economy != null && economy.getBalance(player) >= rounded;

            case CUSTOM:
                double balance = Double.parseDouble(PlaceholderAPI.setPlaceholders(player, currency.getBalancePlaceholder()));
                return (balance >= rounded);

            default:
                return false;
        }
    }

    public double getBalance(OfflinePlayer player, Currency currency) {

        switch (currency.getCurrencyType()) {

            case VAULT:
                if (ArtemisEconomyHook.isAvailable()) {
                    return ArtemisEconomyHook.get().getBalance(player);
                }
                return economy != null ? economy.getBalance(player) : 0;

            case CUSTOM:
                return Double.parseDouble(PlaceholderAPI.setPlaceholders(player, currency.getBalancePlaceholder()));

            default:
                return 0;
        }
    }
}
