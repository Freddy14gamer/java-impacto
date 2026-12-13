package dev.freddy.trueque;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class Trueque {
    record Offer(String person,String book,String wants) {}

    static String cycles(List<String> lines) {
        Map<String,Offer> owners = new LinkedHashMap<>();
        var people = new HashSet<String>();
        for (String row : lines) {
            var f = row.split(";",-1);
            if (f.length != 3 || Arrays.stream(f).anyMatch(String::isBlank)
                    || f[1].equals(f[2]) || !people.add(f[0]) || owners.containsKey(f[1]))
                throw new IllegalArgumentException("Oferta inválida o repetida: " + row);
            owners.put(f[1],new Offer(f[0],f[1],f[2]));
        }
        var visited = new HashSet<Offer>();
        var out = new StringJoiner("\n");
        int count = 0;
        for (Offer first : owners.values()) {
            var path = new ArrayList<Offer>();
            var index = new HashMap<Offer,Integer>();
            var next = first;
            while (next != null && visited.add(next)) {
                index.put(next,path.size());
                path.add(next);
                next = owners.get(next.wants);
            }
            if (!index.containsKey(next)) continue;
            out.add("Ronda " + (++count));
            for (var receiver : path.subList(index.get(next),path.size())) {
                Offer giver = owners.get(receiver.wants);
                out.add(giver.person + " entrega " + giver.book + " a " + receiver.person);
                people.remove(receiver.person);
            }
        }
        return out.add("Sin intercambio: " + new TreeSet<>(people)).toString();
    }

    static String run(Path file) throws IOException { return cycles(Files.readAllLines(file)); }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) throw new IllegalArgumentException("Indica un archivo de entrada UTF-8");
        Path input = Path.of(args[0]).toAbsolutePath();
        System.out.println(run(input));
    }
}
