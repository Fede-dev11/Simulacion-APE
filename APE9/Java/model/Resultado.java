package model;

import java.util.List;

/** Datos de una ejecución del método de aceptación-rechazo. */
public class Resultado {
    private final int n;
    private final List<Double> aceptados;
    private final List<Double> rechazados;
    private final List<Double> uAceptados;
    private final List<Double> uRechazados;
    private final double eficiencia;

    public Resultado(int n, List<Double> aceptados, List<Double> rechazados,
                     List<Double> uAceptados, List<Double> uRechazados) {
        this.n = n;
        this.aceptados = List.copyOf(aceptados);
        this.rechazados = List.copyOf(rechazados);
        this.uAceptados = List.copyOf(uAceptados);
        this.uRechazados = List.copyOf(uRechazados);
        this.eficiencia = n == 0 ? 0 : 100.0 * aceptados.size() / n;
    }

    public int getN() { return n; }
    public List<Double> getAceptados() { return aceptados; }
    public List<Double> getRechazados() { return rechazados; }
    public List<Double> getuAceptados() { return uAceptados; }
    public List<Double> getuRechazados() { return uRechazados; }
    public double getEficiencia() { return eficiencia; }
}
