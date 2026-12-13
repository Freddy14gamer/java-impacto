package dev.freddy.cita;

import java.util.*;
import java.util.regex.Pattern;
import java.text.Normalizer;
import java.util.stream.Collectors;

class Index {
    record Doc(String id,String text,Map<String,Long> counts,int size) {}
    record Hit(String id,String quote,double score,List<String> absent,Set<String> missingNumbers,
               boolean negationChanged,boolean ambiguousNumber) {
        boolean review() {
            return negationChanged || ambiguousNumber || !missingNumbers.isEmpty() || !absent.isEmpty();
        }
        String show() {
            var result = new StringJoiner("\n");
            result.add("[" + id + "] " + quote);
            result.add(String.format(Locale.ROOT,"BM25 %.3f | %s",score,
                    review() ? "REVISAR" : "Coincidencia léxica, comprobar contexto"));
            if (!absent.isEmpty()) result.add("Términos ausentes: " + absent);
            if (!missingNumbers.isEmpty()) result.add("Cifras sin respaldo: " + missingNumbers);
            if (ambiguousNumber) result.add("Hay varias cifras. Comprobar a qué corresponde cada una.");
            if (negationChanged) result.add("Revisar negación");
            return result.toString();
        }
    }
    private static final Set<String> STOP = Set.of("la","el","los","las","de","del","durante","para",
            "un","una","a","en","y","se","con","es","al","que","por","cuanto","cuantos","como");
    private static final Set<String> NEG = Set.of("no","nunca","sin","tampoco");
    private static final Pattern WORD = Pattern.compile("[+-]?[0-9]+(?:[.,:/-][0-9]+)*%?|[\\p{L}]+");
    private static final double K1 = 1.2, B = 0.75;
    private final List<Doc> docs = new ArrayList<>();
    private final Map<String,Integer> frequencies = new HashMap<>();
    private final double average;

    static List<String> tokenize(String input) {
        String plain = Normalizer.normalize(input.toLowerCase(Locale.ROOT),Normalizer.Form.NFD)
                .replaceAll("\\p{M}+","");
        return WORD.matcher(plain).results().map(r -> r.group()).filter(s -> !STOP.contains(s)).toList();
    }

    Index(List<String> rows) {
        var ids = new HashSet<String>();
        for (String row : rows) {
            String[] f = row.split("\t",-1);
            if (f.length != 2 || !f[0].matches("[A-Za-z0-9_-]+") || !ids.add(f[0]))
                throw new IllegalArgumentException("Identificador duplicado o TSV inválido");
            var terms = tokenize(f[1]);
            if (terms.isEmpty()) throw new IllegalArgumentException("Fragmento vacío: " + f[0]);
            var counts = terms.stream().collect(Collectors.groupingBy(t -> t,Collectors.counting()));
            docs.add(new Doc(f[0],f[1],counts,terms.size()));
            counts.keySet().forEach(t -> frequencies.merge(t,1,Integer::sum));
        }
        average = docs.stream().mapToInt(Doc::size).average()
                .orElseThrow(() -> new IllegalArgumentException("Corpus vacío"));
    }

    private double weight(String word, Doc doc) {
        long tf = doc.counts.getOrDefault(word,0L);
        if (tf == 0) return 0;
        int df = frequencies.get(word);
        double idf = Math.log1p((docs.size()-df+0.5)/(df+0.5));
        return idf*tf*(K1+1)/(tf + K1*(1-B+B*doc.size/average));
    }

    private static boolean number(String t) { return !Character.isLetter(t.charAt(0)); }

    List<Hit> search(String query) {
        var terms = tokenize(query).stream().distinct().toList();
        var keys = terms.stream().filter(t -> !number(t) && !NEG.contains(t)).toList();
        if (keys.isEmpty()) return List.of();
        var hits = new ArrayList<Hit>();
        for (var doc : docs) {
            var absent = keys.stream().filter(t -> !doc.counts.containsKey(t)).toList();
            // Las cifras y la negación se comprueban después. No deben arrastrar un documento ajeno.
            if (absent.size()*2 > keys.size()) continue;
            double score = keys.stream().mapToDouble(t -> weight(t,doc)).sum();
            var unsupported = new TreeSet<String>();
            for (var t : terms) if (number(t) && !doc.counts.containsKey(t)) unsupported.add(t);
            boolean mismatch = terms.stream().anyMatch(NEG::contains)
                    != doc.counts.keySet().stream().anyMatch(NEG::contains);
            boolean many = terms.stream().anyMatch(Index::number)
                    && doc.counts.keySet().stream().filter(Index::number).count() > 1;
            hits.add(new Hit(doc.id,doc.text,score,absent,unsupported,mismatch,many));
        }
        return hits.stream().sorted(Comparator.comparingDouble(Hit::score).reversed()
                .thenComparing(Hit::id)).limit(3).toList();
    }

    String report(String query) {
        var hits = search(query);
        if (hits.isEmpty()) return "Sin evidencia suficiente en el corpus";
        return hits.stream().map(Hit::show).collect(Collectors.joining("\n\n"));
    }
}
