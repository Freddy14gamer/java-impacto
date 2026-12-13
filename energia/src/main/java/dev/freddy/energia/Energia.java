package dev.freddy.energia;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.math.*;

public class Energia {
    static String display(BigDecimal value) {
        return value.setScale(2,RoundingMode.HALF_UP).toPlainString();
    }

    static String plan(List<String> rows) {
        if (rows.size() != 2) throw new IllegalArgumentException("Se esperan dos líneas");
        var f = rows.getFirst().split(";",-1);
        if (f.length != 3) throw new IllegalArgumentException("Faltan duración, potencia o inicio");
        int hours = Integer.parseInt(f[0]), current = Integer.parseInt(f[2]);
        var kw = new BigDecimal(f[1]).movePointLeft(3);
        var prices = rows.getLast().split(";",-1);
        if (prices.length > 24 || hours <= 0 || hours > prices.length || kw.signum() <= 0 ||
                current < 0 || current > prices.length-hours) throw new IllegalArgumentException("Fuera de rango");
        BigDecimal best = null, baseline = null;
        int start = -1;
        for (int i = 0; i <= prices.length-hours; i++) {
            var cost = BigDecimal.ZERO;
            boolean free = true;
            for (int j = i; j < i+hours; j++) {
                if (prices[j].equals("X")) { free = false; continue; }
                var price = new BigDecimal(prices[j]);
                if (price.signum() < 0) throw new IllegalArgumentException("Precio negativo");
                cost = cost.add(price.multiply(kw));
            }
            if (!free) continue;
            if (i == current) baseline = cost;
            if (best == null || best.compareTo(cost) > 0) { best = cost; start = i; }
        }
        if (best == null) return "Sin franja disponible";
        return "Inicio %02d:00 | costo %s".formatted(start,display(best)) +
                (baseline == null ? " | horario actual bloqueado" : " | ahorro " + display(baseline.subtract(best)));
    }

    static String run(Path file) throws IOException { return plan(Files.readAllLines(file)); }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) throw new IllegalArgumentException("Indica un archivo de entrada UTF-8");
        Path input = Path.of(args[0]).toAbsolutePath();
        System.out.println(run(input));
    }
}
