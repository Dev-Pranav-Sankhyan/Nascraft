package com.artemis.market.market.unit.plot;

import com.artemis.market.market.unit.Item;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Collections;
import java.util.List;

public class PlotData {

    private final List<Double> values;

    public PlotData(Item item) {
        values = item.getPrice().getValuesPastHour();
    }

    public int[] getYPositions(int size, int offset, boolean polygon, boolean precise) {
        int[] y;
        // Y points
        if(polygon) {
            y = new int[values.size()+2];
        } else {
            y = new int[values.size()];
        }

        double maxValue = Collections.max(values);
        double minValue = Collections.min(values);

        int i = 0;
        for (double value : values) {
            int maxh = (int) Math.round(size * 0.8);
            y[i] = (int) ((Math.round((maxh - maxh * (value - minValue) / (maxValue - minValue))) + offset) + Math.round(size * 0.05));
            i++;
        }

        if(polygon) {
            y[values.size()] = offset;
            y[values.size()+1] = offset;
        }

        return y;
    }

    public int[] getXPositions(int size, int offset, boolean polygon) {


        float z = (float) size /(values.size()-1);
        int[] x;

        if(polygon) {
            x = new int[values.size()+2];
        } else {
            x = new int[values.size()];
        }

        int j;
        for (j = 0; j < (values.size()); j++) {
            x[j] = Math.round(z*j + offset);
        }

        if(polygon) {
            x[values.size()] = size + offset;
            x[values.size()+1] = offset;
        }

        return x;
    }

    public int getNPoints(boolean polygon) { return polygon ? values.size() + 2 : values.size(); }

    public boolean isGoingUp() {


        return values.get(0) < values.get(values.size()-1);
    }

    public String getChange() {

        NumberFormat formatter = new DecimalFormat("#0.0");

        return formatter.format((-100 + values.get(values.size()-1)*100/values.get(0))) + "%";
    }

    public double[] getLowestValue(int size, int points) {

        float z = (float) size /(points-1);

        Double min = Collections.min(values);

        return new double[]{min, z*values.lastIndexOf(min)};
    }

    public double[] getHighestValue(int size, int points) {

        float z = (float) size /(points-1);

        double max = Collections.max(values);

        return new double[]{max, z*values.lastIndexOf(max)};
    }

    public int[] getExtremePositions(int offset, int size) {

        if (Collections.min(values) == Collections.max(values))
            return new int[]{0, 0};

        int graphArea = (int) Math.round(size*0.9);
        return new int[]{offset + size-graphArea, offset + graphArea};

    }

}
