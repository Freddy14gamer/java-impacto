package dev.freddy.subtitulos;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.*;
import java.util.*;

class SubtitulosTest {
    @Test void example() throws Exception {
        assertTrue(Subtitulos.run(Path.of("ejemplo.txt").toAbsolutePath()).contains("#2 lectura rápida"));
    }

    @Test void validTiming() {
        assertEquals("Sin alertas",Subtitulos.check("1\r\n00:00:00,000 --> 00:00:01,000\r\nHola"));
    }

    @Test void rejectsImpossibleMinutes() {
        assertThrows(IllegalArgumentException.class, () -> Subtitulos.millis("00:90:00,000"));
    }
}
