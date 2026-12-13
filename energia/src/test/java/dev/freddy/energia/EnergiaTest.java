package dev.freddy.energia;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.*;
import java.util.*;

class EnergiaTest {
    @Test void example() throws Exception {
        assertTrue(Energia.run(Path.of("ejemplo.txt").toAbsolutePath()).contains("03:00 | costo 1.05"));
    }

    @Test void noContinuousWindow() {
        assertEquals("Sin franja disponible",Energia.plan(List.of("2;50;0","1;X;1")));
    }

    @Test void blockedCurrentHasNoSavingsEstimate() {
        assertTrue(Energia.plan(List.of("1;500;0","X;1")).contains("actual bloqueado"));
    }
}
