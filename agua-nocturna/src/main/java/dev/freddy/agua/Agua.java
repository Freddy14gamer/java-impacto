package dev.freddy.agua;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.time.*;

public class Agua {
    static String analyze(List<String> rows) {
        long threshold = Long.parseLong(rows.getFirst());
        if (threshold <= 0) throw new IllegalArgumentException("Umbral no positivo");
        Map<LocalDate,Map<Integer,Long>> days = new TreeMap<>();
        for (String row : rows.subList(1,rows.size())) {
            var f = row.split(";",-1);
            var time = LocalDateTime.parse(f[0]);
            if (f.length != 2 || !time.equals(time.withMinute(0).withSecond(0).withNano(0)))
                throw new IllegalArgumentException("Usa horas exactas: " + row);
            long reading = Long.parseLong(f[1]);
            if (reading < 0) throw new IllegalArgumentException("Medidor negativo");
            var night = days.computeIfAbsent(time.toLocalDate(), k -> new TreeMap<>());
            if (night.put(time.getHour(),reading) != null) throw new IllegalArgumentException("Hora repetida");
        }
        var out = new StringJoiner("\n");
        for (var entry : days.entrySet()) {
            var night = entry.getValue();
            String date = entry.getKey() + "  ";
            if (!night.keySet().containsAll(List.of(1,2,3,4,5))) {
                out.add(date + "Datos incompletos");
                continue;
            }
            long min = Long.MAX_VALUE;
            for (int h = 2; h <= 5; h++) min = Math.min(min, night.get(h) - night.get(h-1));
            if (min < 0) out.add(date + "Revisar medidor");
            else out.add(date + (min >= threshold ? "ALERTA" : "Sin alerta")
                    + " | " + (night.get(5)-night.get(1)) + " L | mínimo " + min + " L/h");
        }
        return out.toString();
    }

    static String run(Path file) throws IOException { return analyze(Files.readAllLines(file)); }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) throw new IllegalArgumentException("Indica un archivo de entrada UTF-8");
        Path input = Path.of(args[0]).toAbsolutePath();
        System.out.println(run(input));
    }
}
