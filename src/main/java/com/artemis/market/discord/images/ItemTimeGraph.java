package com.artemis.market.discord.images;

import com.artemis.market.chart.price.ChartType;
import com.artemis.market.formatter.Formatter;
import com.artemis.market.formatter.Style;
import com.artemis.market.chart.price.ItemChart;
import com.artemis.market.market.unit.Item;

import java.awt.*;
import java.awt.image.BufferedImage;

public class ItemTimeGraph {

    public static BufferedImage getImage(Item item, ChartType chartType, String userid) {

        BufferedImage image = new BufferedImage(610, 290, BufferedImage.TYPE_INT_ARGB);

        Graphics graphics = image.getGraphics();

        graphics.drawImage(ItemChart.getImage(item, chartType, userid, 600, 250), 5, 40, null);

        graphics.drawImage(item.getIcon(), 40, 0, 50, 50, null);

        graphics.setFont(new Font("Arial", Font.BOLD, 23));

        graphics.setColor(new Color(255, 255, 255));
        graphics.drawString(item.getName() + " | " + Formatter.plainFormat(item.getCurrency(), item.getPrice().getValue(), Style.ROUND_BASIC), 95, 38);

        graphics.dispose();

        return image;
    }

}
