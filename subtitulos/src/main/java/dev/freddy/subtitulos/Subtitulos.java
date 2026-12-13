package dev.freddy.subtitulos;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Pattern;

public class Subtitulos {
    static final int CPS = 18, WIDTH = 42;
    static final Pattern TIME = Pattern.compile("([0-9]{2}):([0-5][0-9]):([0-5][0-9]),([0-9]{3})");

    static long millis(String value) {
        var m = TIME.matcher(value);
        if (!m.matches()) throw new IllegalArgumentException("Tiempo inválido: " + value);
        return ((Long.parseLong(m.group(1))*60 + Long.parseLong(m.group(2)))*60
                + Long.parseLong(m.group(3)))*1000 + Long.parseLong(m.group(4));
    }

    static String check(String text) {
        long previousEnd = 0;
        var issues = new StringJoiner("\n");
        for (String block : text.replace("\r","").replace("\uFEFF","").strip().split("\\n[ \\t]*\\n+")) {
            String[] rows = block.split("\n");
            if (rows.length < 3) throw new IllegalArgumentException("Bloque incompleto");
            String id = "#" + Integer.parseInt(rows[0].strip()) + " ";
            var times = rows[1].split(" --> ");
            if (times.length != 2) throw new IllegalArgumentException(id + "tiempos inválidos");
            long start = millis(times[0]), end = millis(times[1]);
            if (start >= end) { issues.add(id + "duración inválida"); continue; }
            if (start < previousEnd) issues.add(id + "superposición");
            previousEnd = Math.max(previousEnd,end);
            long length = 0;
            for (int i = 2; i < rows.length; i++) {
                int count = rows[i].codePointCount(0,rows[i].length());
                length += count;
                if (count > WIDTH) issues.add(id + "línea extensa");
            }
            if (length*1000 > (end-start)*CPS) issues.add(id + "lectura rápida");
        }
        return issues.length() == 0 ? "Sin alertas" : issues.toString();
    }

    static String run(Path file) throws IOException { return check(Files.readString(file)); }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) throw new IllegalArgumentException("Indica un archivo de entrada UTF-8");
        Path input = Path.of(args[0]).toAbsolutePath();
        System.out.println(run(input));
    }
}
