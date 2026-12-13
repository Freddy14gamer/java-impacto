package dev.freddy.horario;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.*;
import java.util.*;

class HorarioTest {
    @Test void example() throws Exception {
        assertTrue(Horario.run(Path.of("ejemplo.txt").toAbsolutePath()).contains("Redes LU 14:00"));
    }

    @Test void isolatesConflict() {
        String result = Horario.solve(List.of("X;LU;08:00;09:00","Y;LU;08:30;11:00","Z;MA;08:00;09:00"));
        assertEquals("Conflicto entre [X, Y]", result);
    }

    @Test void adjacentIsAllowed() {
        assertFalse(Horario.solve(List.of("A;LU;08:00;09:00","B;LU;09:00;10:00")).contains("Conflicto"));
    }
}
