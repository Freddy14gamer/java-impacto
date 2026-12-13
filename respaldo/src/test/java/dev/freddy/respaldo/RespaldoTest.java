package dev.freddy.respaldo;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.*;
import java.util.*;

class RespaldoTest {
    @Test void example() throws Exception {
        assertTrue(Respaldo.run(Path.of("ejemplo.txt").toAbsolutePath()).contains("CAMBIÓ datos.txt"));
    }

    @Test void identicalFiles() {
        assertEquals("Sin diferencias",Respaldo.diff(Map.of("a","x"),Map.of("a","x")));
    }

    @Test void missingAndExtra() throws Exception {
        var report = Respaldo.run(Path.of("ejemplo.txt"));
        assertTrue(report.contains("FALTA tarea.txt"));
        assertTrue(report.contains("EXTRA otro.txt"));
    }
}
