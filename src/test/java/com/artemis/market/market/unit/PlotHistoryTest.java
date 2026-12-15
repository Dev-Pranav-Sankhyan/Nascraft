package com.artemis.market.market.unit;

import com.artemis.market.market.unit.plot.PlotData;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PlotHistoryTest {
    @Test
    void publicationPreservesEarlierHistoryAndPlot() {
        Price price = mock(Price.class, CALLS_REAL_METHODS);
        Item item = mock(Item.class);
        when(item.getPrice()).thenReturn(price);
        price.initializeHourValues(10);
        List<Double> old = price.getValuesPastHour();
        var cursor = old.iterator();
        var previousPlot = new PlotData(item);

        price.addValueToShortTermStorage();

        assertEquals(10.0, cursor.next());
        assertEquals(Collections.nCopies(60, 10.0), old);
        var newHistory = price.getValuesPastHour();
        assertEquals(60, newHistory.size());
        assertEquals(0.0, newHistory.getLast());
        assertEquals(previousPlot.getNPoints(true), previousPlot.getXPositions(100, 0, true).length);
        assertEquals(previousPlot.getNPoints(true), previousPlot.getYPositions(100, 0, true, true).length);
        assertEquals(10.0, previousPlot.getLowestValue(100, 60)[0]);
        assertEquals(0.0, new PlotData(item).getLowestValue(100, 60)[0]);
    }
}
