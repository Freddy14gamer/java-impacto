package dev.freddy.racion;

import org.junit.jupiter.api.Test;
import java.nio.file.*;
import java.util.*;
import static dev.freddy.racion.DemandModel.*;
import static org.junit.jupiter.api.Assertions.*;

class DemandModelTest {
    List<Day> sample() throws Exception { return parse(Files.readAllLines(Path.of("comedor.csv"))); }

    @Test void holdoutDemandNeverUsedInForecast() throws Exception {
        var data = sample();
        var a = data.getLast();
        var b = new Day(a.date(),a.reservations(),a.event(),99999);
        var history = data.subList(0,data.size()-1);
        assertEquals(forecast(history,a,2),forecast(history,b,2));
    }

    @Test void futureRowRejected() throws Exception {
        var data = sample();
        assertThrows(IllegalArgumentException.class, () -> forecast(data,data.getLast(),1));
    }

    @Test void penaltyMonotonicity() throws Exception {
        var data = sample();
        var past = data.subList(0,55);
        assertTrue(forecast(past,data.getLast(),4).order() >= forecast(past,data.getLast(),1).order());
    }

    @Test void warnsOnExtrapolation() throws Exception {
        var data = sample();
        var target = new Day(data.getLast().date().plusDays(1),800,true,0);
        assertTrue(forecast(data,target,2).unfamiliar());
    }

    @Test void baselineUsesSameHorizon() throws Exception {
        var data = sample();
        assertEquals(42,backtest(data,2,true).days());
        assertEquals(42,backtest(data,2,false).days());
        var first = backtest(data.subList(0,15),1,true);
        assertEquals(Math.abs(data.get(14).actual()-data.get(7).actual()),first.absoluteError());
    }

    @Test void noCalendarGaps() {
        assertThrows(IllegalArgumentException.class, () -> parse(List.of("fecha;reservas;evento;demanda",
                "2026-01-01;10;0;14","2026-01-03;10;0;14")));
    }
}
