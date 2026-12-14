package com.artemis.market.config.lang;

import com.artemis.market.ArtemisMarket;
import com.artemis.market.config.Config;
import com.artemis.market.formatter.Formatter;
import com.artemis.market.formatter.Separator;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.*;

public class Lang {

    private YamlConfiguration lang;

    private final MiniMessage miniMessage;

    private static Lang instance;

    public static Lang get() { return instance == null ? instance = new Lang() : instance; }

    private Lang() {

        saveResourceIfNotExists("langs/en_US.yml");
        saveResourceIfNotExists("langs/es_ES.yml");

        File language = new File(ArtemisMarket.getInstance().getDataFolder().getPath() + "/langs/" + Config.getInstance().getSelectedLanguage() + ".yml");

        if (!language.exists()) {
            ArtemisMarket.getInstance().getLogger().severe("Lang file selected does not exist!");
            ArtemisMarket.getInstance().getPluginLoader().disablePlugin(ArtemisMarket.getInstance());
        }

        lang = YamlConfiguration.loadConfiguration(language);
        applyBundledDefaults();

        this.miniMessage = MiniMessage.miniMessage();
        Formatter.setSeparator(Separator.valueOf(message(Message.SEPARATOR).toUpperCase()));
    }

    public void reload() {

        File language = new File(ArtemisMarket.getInstance().getDataFolder().getPath() + "/langs/" + Config.getInstance().getSelectedLanguage() + ".yml");

        if (!language.exists()) {
            ArtemisMarket.getInstance().getLogger().severe("Lang file selected does not exist!");
            ArtemisMarket.getInstance().getPluginLoader().disablePlugin(ArtemisMarket.getInstance());
        }

        lang = YamlConfiguration.loadConfiguration(language);
        applyBundledDefaults();
        Formatter.setSeparator(Separator.valueOf(message(Message.SEPARATOR).toUpperCase()));
    }

    private void applyBundledDefaults() {
        String selected = Config.getInstance().getSelectedLanguage();
        InputStream in = ArtemisMarket.getInstance().getResource("langs/" + selected + ".yml");
        if (in == null) in = ArtemisMarket.getInstance().getResource("langs/en_US.yml");
        if (in == null) return;
        try (Reader reader = new InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8)) {
            lang.setDefaults(YamlConfiguration.loadConfiguration(reader));
        } catch (IOException e) {
            ArtemisMarket.getInstance().getLogger().warning("Could not load bundled lang defaults: " + e.getMessage());
        }
    }

    private void saveResourceIfNotExists(String resourcePath) {
        File resourceFile = new File(ArtemisMarket.getInstance().getDataFolder().getPath() + "/" + resourcePath);
        if (!resourceFile.exists()) ArtemisMarket.getInstance().saveResource(resourcePath, false);
    }

    public void message(Player player, Message lang) {
        player.sendMessage(miniMessage.deserialize(this.lang.getString(lang.name().toLowerCase())));
    }

    public void message(Player player, String msg) {
        player.sendMessage(miniMessage.deserialize(msg));
    }

    public String message(Message lang) {
        if (!this.lang.contains(lang.name().toLowerCase())) {
            ArtemisMarket.getInstance().getLogger().warning("Lang section not found: " + lang.name().toLowerCase());
            return "Lang section not found: " + lang.name().toLowerCase();
        }
        return this.lang.getString(lang.name().toLowerCase()).replace("&", "§"); }

    public void message(Player player, Message lang, String worth, String amount, String name) {
        if (!this.lang.contains(lang.name().toLowerCase())) {
            ArtemisMarket.getInstance().getLogger().warning("Lang section not found: " + lang.name().toLowerCase());
        }
        player.sendMessage(miniMessage.deserialize(this.lang.getString(lang.name().toLowerCase())
                .replace("[WORTH]", worth)
                .replace("[AMOUNT]", amount)
                .replace("[NAME]", name)));
    }

    public void message(Player player, Message lang, String placeholder, String replacement) {

        player.sendMessage(miniMessage.deserialize(this.lang.getString(lang.name().toLowerCase())
                .replace(placeholder, replacement)));
    }

    public void message(Player player, Message lang, String placeholder1, String replacement1, String placeholder2, String replacement2, String placeholder3, String replacement3) {

        player.sendMessage(miniMessage.deserialize(this.lang.getString(lang.name().toLowerCase())
                .replace(placeholder1, replacement1)
                .replace(placeholder2, replacement2)
                .replace(placeholder3, replacement3)));
    }

    public String message(Message lang, String worth, String amount, String name) {
        return this.lang.getString(lang.name().toLowerCase())
                .replace("&", "§")
                .replace("[WORTH]", worth)
                .replace("[AMOUNT]", amount)
                .replace("[NAME]", name);
    }

    public String message(Message lang, String placeholder, String replacement) {
        return this.lang.getString(lang.name().toLowerCase())
                .replace("&", "§")
                .replace(placeholder, replacement);
    }

    public String message(Message lang, String placeholder1, String replacement1, String placeholder2, String replacement2, String placeholder3, String replacement3) {
        return this.lang.getString(lang.name().toLowerCase())
                .replace("&", "§")
                .replace(placeholder1, replacement1)
                .replace(placeholder2, replacement2)
                .replace(placeholder3, replacement3);
    }
}
