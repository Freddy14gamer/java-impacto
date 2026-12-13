package dev.freddy.aula;

import java.util.*;

final class Mastery {
    record Attempt(String skill,boolean correct) {}
    record Model(double prior,double guess,double slip,double learn) {
        Model {
            for (double v : new double[]{prior,guess,slip,learn})
                if (!(v > 0 && v < 1)) throw new IllegalArgumentException("Probabilidad inválida");
            if (slip + guess >= 1) throw new IllegalArgumentException("Modelo sin poder discriminante");
        }
        double probability(double known) {
            return known*(1-slip) + (1-known)*guess;
        }
        double update(double known,boolean correct) {
            double success = probability(known);
            double posterior = correct ? known*(1-slip)/success : known*slip/(1-success);
            return posterior + (1-posterior)*learn;
        }
    }

    static final Model DEFAULT = new Model(0.25,1.0/3,0.1,0.15);
    record Progress(double known,int attempts) {}

    static Map<String,Progress> replay(List<String> skills,List<Attempt> history) {
        var state = new LinkedHashMap<String,Progress>();
        for (String skill : skills) state.put(skill,new Progress(DEFAULT.prior,0));
        for (Attempt a : history) {
            var old = state.get(a.skill);
            if (old != null) state.put(a.skill,new Progress(DEFAULT.update(old.known,a.correct),old.attempts+1));
        }
        return state;
    }

    static String choose(Map<String,Progress> state, List<Attempt> history) {
        // Explorar cada tema una vez. Evitar insistir en uno solo después de dos intentos seguidos.
        for (var e : state.entrySet()) if (e.getValue().attempts == 0) return e.getKey();
        int n = history.size();
        String skip = n >= 2 && state.size()>1 && history.get(n-1).skill.equals(history.get(n-2).skill)
                ? history.getLast().skill : "";
        return state.keySet().stream().filter(k -> !k.equals(skip)).min(Comparator
                .comparingDouble((String k) -> state.get(k).known)
                .thenComparingInt(k -> state.get(k).attempts).thenComparing(k -> k)).orElseThrow();
    }

    // Predecir antes de incorporar la respuesta evita medir con información del futuro.
    static double brier(List<Attempt> attempts) {
        if (attempts.isEmpty()) throw new IllegalArgumentException("Sin datos");
        Map<String,Double> mastery = new HashMap<>();
        double error = 0;
        for (var a : attempts) {
            double p = mastery.getOrDefault(a.skill,DEFAULT.prior);
            double residual = DEFAULT.probability(p) - (a.correct ? 1 : 0);
            error += residual*residual;
            mastery.put(a.skill,DEFAULT.update(p,a.correct));
        }
        return error / attempts.size();
    }
}
