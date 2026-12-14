package com.artemis.market;

import com.artemis.market.config.Config;
import com.artemis.market.database.DatabaseManager;
import com.artemis.market.discord.DiscordBot;
import com.artemis.market.discord.linking.LinkManager;
import com.artemis.market.inventorygui.MarketMenuManager;
import com.artemis.market.managers.DebtManager;
import com.artemis.market.managers.GraphManager;
import com.artemis.market.managers.ImagesManager;
import com.artemis.market.managers.MoneyManager;
import com.artemis.market.managers.TasksManager;
import com.artemis.market.managers.currencies.CurrenciesManager;
import com.artemis.market.market.MarketManager;
import com.artemis.market.market.limitorders.LimitOrdersManager;
import com.artemis.market.portfolio.PortfoliosManager;
import com.artemis.market.sellwand.WandsManager;

public class Services {

    private static Services instance = new Services();

    public static Services get() { return instance; }

    public static void set(Services services) {
        if (services == null) throw new IllegalArgumentException("services");
        instance = services;
    }

    public static void reset() { instance = new Services(); }

    public Config config() { return Config.getInstance(); }

    public DatabaseManager database() { return DatabaseManager.get(); }

    public MarketManager market() { return MarketManager.getInstance(); }

    public DebtManager debt() { return DebtManager.getInstance(); }

    public TasksManager tasks() { return TasksManager.getInstance(); }

    public MoneyManager money() { return MoneyManager.getInstance(); }

    public ImagesManager images() { return ImagesManager.getInstance(); }

    public GraphManager graphs() { return GraphManager.getInstance(); }

    public PortfoliosManager portfolios() { return PortfoliosManager.getInstance(); }

    public LimitOrdersManager limitOrders() { return LimitOrdersManager.getInstance(); }

    public CurrenciesManager currencies() { return CurrenciesManager.getInstance(); }

    public WandsManager wands() { return WandsManager.getInstance(); }

    public LinkManager links() { return LinkManager.getInstance(); }

    public DiscordBot discord() { return DiscordBot.getInstance(); }

    public MarketMenuManager marketMenu() { return MarketMenuManager.getInstance(); }
}
