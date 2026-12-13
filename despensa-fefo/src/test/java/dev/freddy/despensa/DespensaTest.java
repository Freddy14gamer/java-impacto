package dev.freddy.despensa;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.*;
import java.util.*;

class DespensaTest {
    @Test void example() throws Exception {
        assertTrue(Despensa.run(Path.of("ejemplo.txt").toAbsolutePath()).contains("Entregar 15 de A"));
    }

    @Test void simulatesNextVisit() {
        var rows = List.of("2026-01-01;2;2026-01-04","A;2026-02-01;4","B;2026-01-02;3");
        assertTrue(Despensa.plan(rows).contains("llegada: 3 | FEFO: 1"));
    }

    @Test void excludesExpiredAndReportsShortage() {
        var result = Despensa.plan(List.of("2026-01-01;10","A;2025-01-01;8","B;2026-01-01;3"));
        assertTrue(result.contains("Excluir A"));
        assertTrue(result.contains("Faltan: 7"));
    }

    @Test void detectsRepeatedBatches() {
        assertThrows(IllegalArgumentException.class, () -> Despensa.plan(
                List.of("2026-01-01;2","A;2027-01-01;1","A;2027-01-01;1")));
    }
}
