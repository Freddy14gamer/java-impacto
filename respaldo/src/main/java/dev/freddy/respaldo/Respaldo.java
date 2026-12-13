package dev.freddy.respaldo;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.security.*;
import java.io.InputStream;

public class Respaldo {
    static String digest(Path file) throws IOException {
        try {
            var hash = MessageDigest.getInstance("SHA-256");
            try (InputStream input = Files.newInputStream(file,LinkOption.NOFOLLOW_LINKS)) {
                byte[] block = new byte[65536];
                for (int n; (n = input.read(block)) != -1;) hash.update(block,0,n);
            }
            return HexFormat.of().formatHex(hash.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    static Map<String,String> scan(Path root) throws IOException {
        if (!Files.isDirectory(root,LinkOption.NOFOLLOW_LINKS)) throw new IOException("Carpeta inválida: " + root);
        var map = new TreeMap<String,String>();
        try (var walk = Files.walk(root)) {
            for (Path path : (Iterable<Path>) walk::iterator) {
                if (Files.isRegularFile(path,LinkOption.NOFOLLOW_LINKS))
                    map.put(root.relativize(path).toString(), digest(path));
            }
        }
        return map;
    }

    static String diff(Map<String,String> original, Map<String,String> copy) {
        var report = new StringJoiner("\n");
        original.forEach((name,hash) -> {
            if (!copy.containsKey(name)) report.add("FALTA " + name);
            else if (!hash.equals(copy.get(name))) report.add("CAMBIÓ " + name);
        });
        for (String name : copy.keySet()) if (!original.containsKey(name)) report.add("EXTRA " + name);
        return report.length() == 0 ? "Sin diferencias" : report.toString();
    }

    static String run(Path file) throws IOException {
        var lines = Files.readAllLines(file);
        if (lines.size() != 2 || lines.stream().anyMatch(String::isBlank))
            throw new IllegalArgumentException("Indica dos carpetas");
        var a = file.resolveSibling(lines.getFirst());
        var b = file.resolveSibling(lines.getLast());
        if (Files.isSameFile(a,b)) throw new IOException("Las carpetas coinciden");
        return diff(scan(a),scan(b));
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) throw new IllegalArgumentException("Indica un archivo de entrada UTF-8");
        Path input = Path.of(args[0]).toAbsolutePath();
        System.out.println(run(input));
    }
}
