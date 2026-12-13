package dev.freddy.fusion;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.*;
import java.util.*;

class FusionTest {
    @Test void example() throws Exception {
        assertTrue(Fusion.run(Path.of("ejemplo.txt").toAbsolutePath()).contains("Intervalo incompatible"));
    }

    @Test void sameEditAndIndependentChanges() {
        assertEquals("Compatible\na = 2\nb = 3\nc = 4",Fusion.merge(List.of("a;1;2;2","b;1;1;3","c;1;4;1")));
    }

    @Test void deleteVersusEditKeepsBase() {
        var result = Fusion.merge(List.of("x;original;;nuevo"));
        assertTrue(result.contains("REVISAR"));
        assertTrue(result.contains("x = original"));
    }
}
