package dev.freddy.gastos;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.*;
import java.util.*;

class GastosTest {
    @Test void example() throws Exception {
        assertTrue(Gastos.run(Path.of("ejemplo.txt").toAbsolutePath()).contains("Carla → Ana | 33.33"));
    }

    @Test void noTransferForBalancedGroup() {
        assertFalse(Gastos.settle(List.of("J;1,10","K;1.10")).contains("→"));
    }

    @Test void oneCentIsConserved() {
        assertTrue(Gastos.settle(List.of("Z;0.01","A;0")).contains("A → Z | 0.01"));
    }
}
