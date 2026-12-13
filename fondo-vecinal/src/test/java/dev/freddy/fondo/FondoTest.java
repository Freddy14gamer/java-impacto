package dev.freddy.fondo;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.*;
import java.util.*;

class FondoTest {
    @Test void example() throws Exception {
        assertTrue(Fondo.run(Path.of("ejemplo.txt").toAbsolutePath()).contains("Diferencia: 5 puntos"));
    }

    @Test void impossibleCoverageIsExplicit() {
        assertTrue(Fondo.compare(List.of("2","A;N;2;1","B;S;2;2")).contains("inviable"));
    }

    @Test void tieBreaksByCost() {
        assertTrue(Fondo.compare(List.of("3","A;N;3;8","B;N;2;8")).contains("[B]"));
    }
}
