package dev.freddy.gastos;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.math.BigDecimal;

public class Gastos {
    static String money(long cents) { return BigDecimal.valueOf(cents,2).toPlainString(); }

    static String settle(List<String> lines) {
        var paid = new TreeMap<String,Long>();
        long total = 0;
        for (String row : lines) {
            var f = row.split(";",-1);
            if (f.length != 2 || f[0].isBlank() || !f[1].matches("[0-9]+([.,][0-9]{1,2})?"))
                throw new IllegalArgumentException(row);
            long cents = new BigDecimal(f[1].replace(',','.')).movePointRight(2).longValueExact();
            if (paid.put(f[0].strip(),cents) != null) throw new IllegalArgumentException("Nombre repetido");
            total = Math.addExact(total,cents);
        }
        if (paid.isEmpty()) throw new IllegalArgumentException("Sin participantes");
        var debt = new TreeMap<String,Long>();
        var credit = new TreeMap<String,Long>();
        var report = new StringJoiner("\n");
        int pos = 0;
        for (var entry : paid.entrySet()) {
            long share = total / paid.size() + (pos++ < total % paid.size() ? 1 : 0);
            report.add(entry.getKey() + " | cuota " + money(share));
            long balance = entry.getValue() - share;
            if (balance < 0) debt.put(entry.getKey(),-balance);
            if (balance > 0) credit.put(entry.getKey(),balance);
        }
        while (!debt.isEmpty()) {
            String from = debt.firstKey(), to = credit.firstKey();
            long amount = Math.min(debt.get(from),credit.get(to));
            report.add(from + " → " + to + " | " + money(amount));
            debt.compute(from,(k,v) -> v == amount ? null : v-amount);
            credit.compute(to,(k,v) -> v == amount ? null : v-amount);
        }
        return report.toString();
    }

    static String run(Path file) throws IOException { return settle(Files.readAllLines(file)); }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) throw new IllegalArgumentException("Indica un archivo de entrada UTF-8");
        Path input = Path.of(args[0]).toAbsolutePath();
        System.out.println(run(input));
    }
}
