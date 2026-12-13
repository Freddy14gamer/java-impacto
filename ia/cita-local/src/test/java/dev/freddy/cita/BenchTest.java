package dev.freddy.cita;

import org.junit.jupiter.api.Test;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

class BenchTest {
    @Test void recordsFailedParaphraseInsteadOfDiscardingIt() throws Exception {
        var index = new Index(Files.readAllLines(Path.of("manual.tsv")));
        var metrics = Bench.evaluate(index,Files.readAllLines(Path.of("evaluacion.tsv")));
        assertEquals(10,metrics.total());
        assertEquals(9,metrics.topOne());
        assertEquals(9,metrics.verdicts());
        assertEquals(3,metrics.abstentions());
        assertTrue(metrics.errors().getFirst().contains("aparatos"));
    }
}
