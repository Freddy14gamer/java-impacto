package dev.freddy.racion;

import java.time.*;
import java.util.*;

final class DemandModel {
    record Day(LocalDate date,int reservations,boolean event,int actual) {
        Day {
            if (reservations < 0 || actual < 0) throw new IllegalArgumentException("Valor negativo");
        }
        boolean weekend() { return date.getDayOfWeek().getValue() >= 6; }
    }
    record Neighbor(Day day,double distance) {}
    record Forecast(int order,int low,int high,List<Neighbor> neighbors,boolean unfamiliar) {}
    record Evaluation(int days,long absoluteError,long surplus,long shortage,double loss) {
        double mae() { return (double)absoluteError/days; }
    }

    static List<Day> parse(List<String> rows) {
        if (rows.isEmpty() || !rows.getFirst().equals("fecha;reservas;evento;demanda"))
            throw new IllegalArgumentException("Revisa la cabecera del archivo");
        var days = new ArrayList<Day>();
        for (var row : rows.subList(1,rows.size())) {
            var f = row.split(";",-1);
            if (f.length != 4 || !Set.of("0","1").contains(f[2])) throw new IllegalArgumentException(row);
            var day = new Day(LocalDate.parse(f[0]),Integer.parseInt(f[1]),f[2].equals("1"),Integer.parseInt(f[3]));
            if (!days.isEmpty() && !days.getLast().date.plusDays(1).equals(day.date))
                throw new IllegalArgumentException("Se necesitan días consecutivos en orden");
            days.add(day);
        }
        return List.copyOf(days);
    }

    // Las diferencias de contexto se expresan en unidades equivalentes de reservas.
    private static double distance(Day a, Day b) {
        return Math.abs((double)a.reservations-b.reservations)
                + (a.event == b.event ? 0 : 35)
                + (a.weekend() == b.weekend() ? 0 : 16)
                + (a.date.getDayOfWeek() == b.date.getDayOfWeek() ? 0 : 4);
    }

    private static int quantile(List<Neighbor> nearest,Day target,double probability) {
        // Aproximar la demanda adicional a las reservas, conservando posibles ausencias.
        var residuals = nearest.stream().mapToInt(n -> n.day.actual-n.day.reservations).sorted().toArray();
        int index = Math.max(0,(int)Math.ceil(probability*residuals.length)-1);
        long estimate = (long)target.reservations+residuals[index];
        return Math.toIntExact(Math.max(0,estimate));
    }

    static Forecast forecast(List<Day> past,Day target,double shortageCost) {
        if (past.size()<7 || !Double.isFinite(shortageCost) || shortageCost<=0)
            throw new IllegalArgumentException("Se requieren 7 días y un costo relativo positivo");
        if (past.stream().anyMatch(d -> !d.date.isBefore(target.date)))
            throw new IllegalArgumentException("El historial invade el periodo de pronóstico");
        var nearest = past.stream().map(d -> new Neighbor(d,distance(d,target)))
                .sorted(Comparator.comparingDouble(Neighbor::distance)
                        .thenComparing(n -> n.day.date,Comparator.reverseOrder()))
                .limit(7).toList();
        double probability = shortageCost/(1+shortageCost);
        boolean unfamiliar = nearest.getFirst().distance > 25 ||
                nearest.stream().filter(n -> n.day.event == target.event).count() < 3;
        return new Forecast(quantile(nearest,target,probability),quantile(nearest,target,.15),
                quantile(nearest,target,.85),nearest,unfamiliar);
    }

    static Evaluation backtest(List<Day> days, double cost,boolean baseline) {
        if (days.size() <= 14) throw new IllegalArgumentException("La evaluación requiere al menos 15 días");
        long surplus=0, shortage=0;
        for (int i=14;i<days.size();i++) {
            var today = days.get(i);
            int order = baseline ? days.get(i-7).actual : forecast(days.subList(0,i),today,cost).order;
            surplus += Math.max(0,order-today.actual);
            shortage += Math.max(0,today.actual-order);
        }
        return new Evaluation(days.size()-14,surplus+shortage,surplus,shortage,surplus+cost*shortage);
    }
}
