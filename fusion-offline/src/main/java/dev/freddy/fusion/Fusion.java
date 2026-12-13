package dev.freddy.fusion;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.time.LocalDate;

public class Fusion {
    static String merge(List<String> rows) {
        if (rows.isEmpty()) throw new IllegalArgumentException("Ficha vacía");
        var merged = new LinkedHashMap<String,String>();
        var conflicts = new ArrayList<String>();
        for (String row : rows) {
            String[] f = row.split(";",-1);
            if (f.length != 4 || f[0].isBlank() || merged.containsKey(f[0]))
                throw new IllegalArgumentException("Fila incorrecta: " + row);
            String base = f[1], local = f[2], remote = f[3];
            if (local.equals(remote) || remote.equals(base)) merged.put(f[0],local);
            else if (local.equals(base)) merged.put(f[0],remote);
            else {
                merged.put(f[0],base);
                conflicts.add(f[0] + " | local: " + local + " | remoto: " + remote);
            }
        }
        var start = merged.getOrDefault("inicio","");
        var end = merged.getOrDefault("fin","");
        if (!start.isBlank() && !end.isBlank() && LocalDate.parse(end).isBefore(LocalDate.parse(start)))
            conflicts.add("Intervalo incompatible: fin anterior al inicio");
        var result = new StringJoiner("\n");
        result.add(conflicts.isEmpty() ? "Compatible" : "REVISAR ANTES DE USAR");
        merged.forEach((key,value) -> result.add(key + " = " + value));
        conflicts.forEach(c -> result.add("! " + c));
        return result.toString();
    }

    static String run(Path file) throws IOException { return merge(Files.readAllLines(file)); }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) throw new IllegalArgumentException("Indica un archivo de entrada UTF-8");
        Path input = Path.of(args[0]).toAbsolutePath();
        System.out.println(run(input));
    }
}
