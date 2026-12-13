package dev.freddy.trueque;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.*;
import java.util.*;

class TruequeTest {
    @Test void example() throws Exception {
        assertTrue(Trueque.run(Path.of("ejemplo.txt").toAbsolutePath()).contains("Ana entrega MAT a Inés"));
    }

    @Test void openChainCannotExchange() {
        assertFalse(Trueque.cycles(List.of("A;x;y","B;y;z")).contains("Ronda"));
    }

    @Test void excludesTailEnteringCycle() {
        var result = Trueque.cycles(List.of("A;x;y","B;y;z","C;z;y"));
        assertTrue(result.contains("Sin intercambio: [A]"));
        assertTrue(result.contains("Ronda 1"));
    }
}
