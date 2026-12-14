package com.artemis.market.web;

import com.artemis.market.database.commands.HistorialData;
import com.artemis.market.market.unit.Item;
import com.artemis.market.market.unit.stats.Candle;
import com.artemis.market.support.DatabaseTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.PreparedStatement;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CandleAggregationTest extends DatabaseTest {

    @Test
    @DisplayName("HistorialData.readCandles preserves OHLCV columns from SQLite")
    void sqliteOhlcvRoundTrip() throws Exception {
        Instant t1 = Instant.now().minus(10, ChronoUnit.MINUTES).truncatedTo(ChronoUnit.MINUTES);
        Instant t2 = t1.plus(1, ChronoUnit.MINUTES);
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO prices_day (identifier, bucket_start, open, high, low, close, volume) VALUES (?,?,?,?,?,?,?)")) {
            ps.setString(1, "diamond");
            ps.setString(2, t1.toString());
            ps.setDouble(3, 100.0);
            ps.setDouble(4, 115.0);
            ps.setDouble(5, 95.0);
            ps.setDouble(6, 110.0);
            ps.setDouble(7, 42.0);
            ps.addBatch();

            ps.setString(1, "diamond");
            ps.setString(2, t2.toString());
            ps.setDouble(3, 110.0);
            ps.setDouble(4, 112.0);
            ps.setDouble(5, 102.0);
            ps.setDouble(6, 105.0);
            ps.setDouble(7, 18.0);
            ps.addBatch();
            ps.executeBatch();
        }

        Item item = mock(Item.class);
        when(item.getIdentifier()).thenReturn("diamond");

        List<Candle> candles = HistorialData.getDayCandles(connection, item);
        assertEquals(2, candles.size());
        assertEquals(100.0, candles.get(0).open(), 1e-9);
        assertEquals(115.0, candles.get(0).high(), 1e-9);
        assertEquals(95.0, candles.get(0).low(), 1e-9);
        assertEquals(110.0, candles.get(0).close(), 1e-9);
        assertEquals(42.0, candles.get(0).volume(), 1e-9);
        assertEquals(t1.toEpochMilli(), candles.get(0).time());
    }

    @Test
    @DisplayName("WebApi.bucketCandles aggregates to fixed intervals, merges live price, and trims")
    void bucketCandlesAggregatesAndMergesLive() {
        long base = 1_700_000_100_000L; // aligned to 300_000ms (5m)
        base = (base / 300_000L) * 300_000L;

        List<Candle> raw = List.of(
                new Candle(base, 10, 12, 9, 11, 5),
                new Candle(base + 60_000L, 11, 15, 10, 14, 7),
                new Candle(base + 300_000L, 14, 16, 13, 15, 3)
        );

        // Live price lands inside the second 5m bucket
        List<Candle> out = WebApi.bucketCandles(raw, 300_000L, 18.0, base + 360_000L, 10);
        assertEquals(2, out.size());

        Candle c0 = out.get(0);
        assertEquals(base, c0.time());
        assertEquals(10.0, c0.open(), 1e-9);
        assertEquals(15.0, c0.high(), 1e-9);
        assertEquals(9.0, c0.low(), 1e-9);
        assertEquals(14.0, c0.close(), 1e-9);
        assertEquals(12.0, c0.volume(), 1e-9);

        Candle c1 = out.get(1);
        assertEquals(base + 300_000L, c1.time());
        assertEquals(14.0, c1.open(), 1e-9);
        assertEquals(18.0, c1.high(), 1e-9);
        assertEquals(13.0, c1.low(), 1e-9);
        assertEquals(18.0, c1.close(), 1e-9);
        assertEquals(3.0, c1.volume(), 1e-9);
    }

    @Test
    @DisplayName("WebApi.bucketCandles trims to maxCandles and appends new live bucket when needed")
    void bucketCandlesTrimsAndAppends() {
        long base = 1_700_000_000_000L;
        base = (base / 60_000L) * 60_000L;
        List<Candle> raw = List.of(
                new Candle(base, 10, 11, 9, 10.5, 1),
                new Candle(base + 60_000L, 10.5, 12, 10, 11, 2),
                new Candle(base + 120_000L, 11, 13, 10, 12, 3)
        );
        List<Candle> out = WebApi.bucketCandles(raw, 60_000L, 14.0, base + 180_000L, 2);
        assertEquals(2, out.size());
        assertEquals(base + 120_000L, out.get(0).time());
        assertEquals(base + 180_000L, out.get(1).time());
        assertEquals(12.0, out.get(1).open(), 1e-9);
        assertEquals(14.0, out.get(1).close(), 1e-9);
    }

    @Test
    @DisplayName("WebApi.synthesizeCandles groups price points into OHLCV buckets")
    void synthesizeCandlesGroupsPoints() {
        long base = 1_700_000_100_000L;
        base = (base / 300_000L) * 300_000L;
        List<long[]> times = List.of(
                new long[]{base},
                new long[]{base + 60_000L},
                new long[]{base + 120_000L},
                new long[]{base + 300_000L}
        );
        List<double[]> rows = List.of(
                new double[]{100, 4},
                new double[]{108, 6},
                new double[]{96, 2},
                new double[]{99, 5}
        );

        List<Candle> candles = WebApi.synthesizeCandles(times, rows, 300_000L);
        assertEquals(2, candles.size());
        assertEquals(100.0, candles.get(0).open(), 1e-9);
        assertEquals(108.0, candles.get(0).high(), 1e-9);
        assertEquals(96.0, candles.get(0).low(), 1e-9);
        assertEquals(96.0, candles.get(0).close(), 1e-9);
        assertEquals(12.0, candles.get(0).volume(), 1e-9);

        assertEquals(96.0, candles.get(1).open(), 1e-9);
        assertEquals(99.0, candles.get(1).close(), 1e-9);
        assertEquals(5.0, candles.get(1).volume(), 1e-9);
    }
}
