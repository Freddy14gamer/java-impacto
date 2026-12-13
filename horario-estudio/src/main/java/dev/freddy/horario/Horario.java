package dev.freddy.horario;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.time.LocalTime;

public class Horario {
    record Slot(String name,String day,LocalTime start,LocalTime end) {
        boolean overlaps(Slot other) {
            return day.equals(other.day) && start.isBefore(other.end) && other.start.isBefore(end);
        }
    }

    static boolean search(List<List<Slot>> groups, List<Slot> selected) {
        if (groups.size() == selected.size()) return true;
        for (Slot option : groups.get(selected.size())) {
            if (selected.stream().anyMatch(option::overlaps)) continue;
            selected.add(option);
            if (search(groups,selected)) return true;
            selected.removeLast();
        }
        return false;
    }

    static String solve(List<String> rows) {
        Map<String,List<Slot>> options = new LinkedHashMap<>();
        for (String row : rows) {
            var f = row.split(";",-1);
            if (f.length != 4 || f[0].isBlank() || !Set.of("LU","MA","MI","JU","VI","SA","DO").contains(f[1]))
                throw new IllegalArgumentException(row);
            var slot = new Slot(f[0],f[1],LocalTime.parse(f[2]),LocalTime.parse(f[3]));
            if (!slot.start.isBefore(slot.end)) throw new IllegalArgumentException(row);
            options.computeIfAbsent(slot.name,k -> new ArrayList<>()).add(slot);
        }
        if (options.isEmpty() || options.size() > 20) throw new IllegalArgumentException("Usa de 1 a 20 grupos");
        var groups = new ArrayList<>(options.values());
        groups.sort(Comparator.comparingInt(List::size));
        List<Slot> selected = new ArrayList<>();
        if (search(groups,selected)) {
            var out = new StringJoiner("\n");
            for (Slot s : selected) out.add(s.name + " " + s.day + " " + s.start + "–" + s.end);
            return out.toString();
        }

        // Si quitar un grupo mantiene el conflicto, ese grupo no lo explica.
        for (int i = groups.size()-1; i >= 0; i--) {
            var removed = groups.remove(i);
            if (search(groups,new ArrayList<>())) groups.add(i,removed);
        }
        return "Conflicto entre " + groups.stream().map(g -> g.getFirst().name).toList();
    }

    static String run(Path file) throws IOException { return solve(Files.readAllLines(file)); }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) throw new IllegalArgumentException("Indica un archivo de entrada UTF-8");
        Path input = Path.of(args[0]).toAbsolutePath();
        System.out.println(run(input));
    }
}
