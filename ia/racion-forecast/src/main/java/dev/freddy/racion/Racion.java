package dev.freddy.racion;

import java.nio.file.*;
import java.io.IOException;
import java.util.*;
import static dev.freddy.racion.DemandModel.*;

public class Racion {
    static String report(List<Day> days, int reservations,boolean event,double cost) {
        if (days.size() < 15) throw new IllegalArgumentException("Usa al menos 15 días de demanda real");
        var tomorrow = new Day(days.getLast().date().plusDays(1),reservations,event,0);
        var prediction = forecast(days,tomorrow,cost);
        var model = backtest(days,cost,false);
        var baseline = backtest(days,cost,true);
        var out = new StringJoiner("\n");
        out.add("Fecha " + tomorrow.date() + " | preparar " + prediction.order() + " porciones");
        out.add("Cuantiles locales 15%–85%: " + prediction.low() + " a " + prediction.high());
        if (prediction.unfamiliar()) out.add("REVISAR: pocos antecedentes comparables");
        out.add("Días consultados por proximidad");
        for (var n : prediction.neighbors())
            out.add(n.day().date()+" | reservas "+n.day().reservations()+" | demanda "+n.day().actual()
                    + (n.day().event() ? " | evento" : "")+" | distancia "+n.distance());
        out.add("\nEvaluación retrospectiva de " + model.days() + " días | costo del faltante " + cost);
        out.add(format("Modelo",model));
        out.add(format("Semana previa",baseline));
        if (model.loss() >= baseline.loss()) out.add("El modelo no mejoró el costo frente a la referencia.");
        return out.toString();
    }

    static String format(String label,Evaluation e) {
        return String.format(Locale.ROOT,"%s | MAE %.2f | sobraron %d | faltaron %d | costo %.2f",
                label,e.mae(),e.surplus(),e.shortage(),e.loss());
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 4 || !Set.of("0","1").contains(args[2]))
            throw new IllegalArgumentException("archivo.csv reservas evento(0/1) costoRelativo");
        var days = parse(Files.readAllLines(Path.of(args[0])));
        System.out.println(report(days,Integer.parseInt(args[1]),args[2].equals("1"),Double.parseDouble(args[3])));
    }
}
