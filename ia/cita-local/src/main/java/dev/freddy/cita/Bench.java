package dev.freddy.cita;

import java.nio.file.*;
import java.io.IOException;
import java.util.*;

public class Bench {
    record Metrics(int total,int topOne,int verdicts,int abstentions,List<String> errors) {
        public String toString() {
            return "Fuente esperada o abstención correcta: " + topOne + "/" + total +
                    "\nAcción correcta: " + verdicts + "/" + total + "\nAbstenciones: " + abstentions +
                    "\nFallos: " + errors;
        }
    }

    static Metrics evaluate(Index index, List<String> rows) {
        int topOne = 0, decisions = 0, abstentions = 0;
        var errors = new ArrayList<String>();
        for (var row : rows) {
            var f = row.split("\t",-1);
            if (f.length != 3 || !Set.of("ok","revisar","abstener").contains(f[1]))
                throw new IllegalArgumentException("Caso inválido: " + row);
            var hits = index.search(f[2]);
            var id = hits.isEmpty() ? "-" : hits.getFirst().id();
            var action = hits.isEmpty() ? "abstener" : hits.getFirst().review() ? "revisar" : "ok";
            if (hits.isEmpty()) abstentions++;
            if (id.equals(f[0])) topOne++;
            if (action.equals(f[1])) decisions++;
            if (!id.equals(f[0]) || !action.equals(f[1])) errors.add(f[2]+" → "+id+" / "+action);
        }
        return new Metrics(rows.size(),topOne,decisions,abstentions,List.copyOf(errors));
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 2) throw new IllegalArgumentException("corpus.tsv evaluacion.tsv");
        System.out.println(evaluate(new Index(Files.readAllLines(Path.of(args[0]))),
                Files.readAllLines(Path.of(args[1]))));
    }
}
