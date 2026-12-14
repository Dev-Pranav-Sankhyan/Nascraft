package com.artemis.market.managers;

import com.artemis.market.ArtemisMarket;
import com.artemis.market.config.Config;
import com.artemis.market.images.ItemTextureProvider;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

public class ImagesManager {

    private static ImagesManager instance;

    public static ImagesManager getInstance() { return instance == null ? instance = new ImagesManager() : instance; }

    private static final BufferedImage PLACEHOLDER = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);

    public static BufferedImage placeholder() { return PLACEHOLDER; }

    public static boolean isPlaceholder(BufferedImage image) { return image == null || image == PLACEHOLDER; }


    public BufferedImage getImage(String identifier) {

        BufferedImage override = loadOverride(identifier);
        if (override != null) return override;

        Material material = resolveMaterial(identifier);
        if (material == null) {
            ArtemisMarket.getInstance().getLogger().info("Unable to resolve material for image: " + identifier);
            return null;
        }

        BufferedImage image = ItemTextureProvider.getImage(material);
        if (image == null) {
            ArtemisMarket.getInstance().getLogger().info("Unable to render texture for material: " + material.name().toLowerCase());
        }
        return image;
    }

    private BufferedImage loadOverride(String identifier) {
        File file = new File(ArtemisMarket.getInstance().getDataFolder(), "images/" + identifier + ".png");
        if (!file.isFile()) return null;

        try (InputStream input = Files.newInputStream(file.toPath())) {
            return ImageIO.read(input);
        } catch (IOException ignored) {
            return null;
        } catch (IllegalArgumentException e) {
            ArtemisMarket.getInstance().getLogger().info("Invalid argument for image: " + identifier);
            return null;
        }
    }

    private Material resolveMaterial(String identifier) {
        FileConfiguration items = Config.getInstance().getItemsFileConfiguration();

        String typeName = items.getString("items." + identifier + ".item-stack.type");
        if (typeName == null) {
            typeName = identifier.replaceAll("\\d", "");
        }

        try {
            return Material.matchMaterial(typeName.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public static byte[] getBytesOfImage(BufferedImage image) {
        ByteArrayOutputStream baosBalance = new ByteArrayOutputStream();
        try {
            ImageIO.write(image, "png", baosBalance);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return baosBalance.toByteArray();
    }

}
