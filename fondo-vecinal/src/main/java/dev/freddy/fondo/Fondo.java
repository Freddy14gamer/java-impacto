package dev.freddy.fondo;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class Fondo {
    record Project(String name,String area,int cost,int points) {}
    record Plan(long points,long cost,List<String> names) {
        boolean betterThan(Plan other) {
            return other == null || points > other.points || points == other.points && cost < other.cost;
        }
        public String toString() { return names + " | " + points + " puntos | gasto " + cost; }
    }

    static String compare(List<String> rows) {
        int budget = Integer.parseInt(rows.getFirst());
        if (budget <= 0 || rows.size() < 2 || rows.size() > 21)
            throw new IllegalArgumentException("Indica presupuesto positivo y 1 a 20 propuestas");
        var projects = new ArrayList<Project>();
        var areas = new HashSet<String>();
        var names = new HashSet<String>();
        for (var row : rows.subList(1,rows.size())) {
            var f = row.split(";",-1);
            if (f.length != 4 || f[0].isBlank() || f[1].isBlank() || !names.add(f[0]))
                throw new IllegalArgumentException(row);
            var p = new Project(f[0],f[1],Integer.parseInt(f[2]),Integer.parseInt(f[3]));
            if (p.points < 0 || p.cost <= 0) throw new IllegalArgumentException(row);
            projects.add(p);
            areas.add(p.area);
        }
        Plan best = null, inclusive = null;
        for (int mask = 0; mask < (1 << projects.size()); mask++) {
            long cost = 0, points = 0;
            var selected = new ArrayList<String>();
            var covered = new HashSet<String>();
            for (int bits = mask; bits != 0; bits &= bits - 1) {
                var p = projects.get(Integer.numberOfTrailingZeros(bits));
                cost += p.cost;
                if (cost > budget) break;
                points += p.points;
                selected.add(p.name);
                covered.add(p.area);
            }
            if (cost > budget) continue;
            var plan = new Plan(points,cost,selected);
            if (plan.betterThan(best)) best = plan;
            if (covered.equals(areas) && plan.betterThan(inclusive)) inclusive = plan;
        }
        return "Máximo: " + best + "\nTodas las zonas: " + (inclusive == null ? "inviable" :
                inclusive + "\nDiferencia: " + (best.points-inclusive.points) + " puntos");
    }

    static String run(Path file) throws IOException { return compare(Files.readAllLines(file)); }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) throw new IllegalArgumentException("Indica un archivo de entrada UTF-8");
        Path input = Path.of(args[0]).toAbsolutePath();
        System.out.println(run(input));
    }
}
