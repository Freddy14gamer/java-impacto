package dev.freddy.agua;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.*;
import java.util.*;

class AguaTest {
    @Test void example() throws Exception {
        assertTrue(Agua.run(Path.of("ejemplo.txt").toAbsolutePath()).contains("ALERTA | 19 L"));
    }

    @Test void incompleteIsNotALeak() {
        assertTrue(Agua.analyze(List.of("1","2026-09-01T02:00;10")).contains("incompletos"));
    }

    @Test void distinguishesResetAndIntermittentConsumption() throws Exception {
        var rows = Files.readAllLines(Path.of("ejemplo.txt"));
        rows.set(3,"2026-09-01T03:00;410");
        assertTrue(Agua.analyze(rows).contains("Revisar medidor"));
        rows.set(3,"2026-09-01T03:00;414");
        assertTrue(Agua.analyze(rows).contains("Sin alerta"));
    }
}
