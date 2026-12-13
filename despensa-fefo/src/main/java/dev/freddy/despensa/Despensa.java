package dev.freddy.despensa;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.time.LocalDate;

public class Despensa {
    record Batch(String id, LocalDate until, int units) {}

    private static long atRisk(List<Batch> batches, int need, LocalDate next) {
        long risk = 0;
        for (Batch b : batches) {
            int dispatched = Math.min(need,b.units);
            need -= dispatched;
            if (b.until.isBefore(next)) risk += b.units - dispatched;
        }
        return risk;
    }

    static String plan(List<String> lines) {
        var header = lines.getFirst().split(";",-1);
        if (header.length != 2 && header.length != 3) throw new IllegalArgumentException("Falta fecha o pedido");
        var date = LocalDate.parse(header[0]);
        int need = Integer.parseInt(header[1]);
        if (need <= 0) throw new IllegalArgumentException("Pedido inválido");
        var ids = new HashSet<String>();
        var batches = new ArrayList<Batch>();
        var out = new StringJoiner("\n");
        for (String row : lines.subList(1,lines.size())) {
            String[] f = row.split(";",-1);
            if (f.length != 3 || f[0].isBlank() || !ids.add(f[0])) throw new IllegalArgumentException(row);
            var batch = new Batch(f[0],LocalDate.parse(f[1]),Integer.parseInt(f[2]));
            if (batch.units <= 0) throw new IllegalArgumentException(row);
            if (batch.until.isBefore(date)) out.add("Excluir " + batch.id);
            else batches.add(batch);
        }
        var next = header.length == 3 ? LocalDate.parse(header[2]) : date.plusDays(7);
        if (!next.isAfter(date)) throw new IllegalArgumentException("Próxima visita inválida");
        long fifo = atRisk(batches,need,next);
        batches.sort(Comparator.comparing(Batch::until).thenComparing(Batch::id));
        long fefo = atRisk(batches,need,next);
        out.add("En riesgo antes de " + next + " | llegada: " + fifo + " | FEFO: " + fefo);
        for (Batch batch : batches) {
            if (need == 0) break;
            int take = Math.min(batch.units, need);
            out.add("Entregar " + take + " de " + batch.id + " | quedan " + (batch.units-take));
            need -= take;
        }
        return out.add("Faltan: " + need).toString();
    }

    static String run(Path file) throws IOException { return plan(Files.readAllLines(file)); }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) throw new IllegalArgumentException("Indica un archivo de entrada UTF-8");
        Path input = Path.of(args[0]).toAbsolutePath();
        System.out.println(run(input));
    }
}
