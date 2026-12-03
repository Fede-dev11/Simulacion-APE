package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.DoubleUnaryOperator;

/** Simula el método de aceptación-rechazo en [0,1]. */
public class MetodoAR {
    private final Random random;

    public MetodoAR(long semilla) { random = new Random(semilla); }

    public Resultado simular(int n, DoubleUnaryOperator f, double m) {
        if (n <= 0) throw new IllegalArgumentException("N debe ser mayor que cero.");
        if (m <= 0) throw new IllegalArgumentException("M debe ser mayor que cero.");
        List<Double> aceptados = new ArrayList<>(), rechazados = new ArrayList<>();
        List<Double> uAceptados = new ArrayList<>(), uRechazados = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            double x = random.nextDouble(), u = random.nextDouble();
            if (u <= f.applyAsDouble(x) / m) {
                aceptados.add(x);
                uAceptados.add(u);
            } else {
                rechazados.add(x);
                uRechazados.add(u);
            }
        }
        return new Resultado(n, aceptados, rechazados, uAceptados, uRechazados);
    }
}
