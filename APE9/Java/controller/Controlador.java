package controller;

import model.MetodoAR;
import model.Resultado;
import view.Vista;

import java.nio.file.Path;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

/** Coordina las dos distribuciones y sus tamaños de muestra. */
public class Controlador {
    private final MetodoAR modelo = new MetodoAR(42);
    private final Vista vista;

    public Controlador() {
        Path carpetaJava = Path.of("Java");
        Path carpetaSalida = Files.isDirectory(carpetaJava)
                ? carpetaJava.resolve("salida") : Path.of("salida");
        try { vista = new Vista(carpetaSalida); }
        catch (Exception e) { throw new RuntimeException("No se pudo preparar la carpeta salida.", e); }
    }

    public void ejecutar() {
        try {
            int[] tamanos = {1000, 5000, 10000};
            procesar("2x", x -> 2 * x, 2, 50.0, tamanos);
            procesar("3x²", x -> 3 * x * x, 3, 100.0 / 3.0, tamanos);
        } catch (Exception e) {
            throw new RuntimeException("Error al generar los resultados Java.", e);
        }
    }

    private void procesar(String nombre, DoubleUnaryOperator f, double m, double teorica, int[] tamanos) throws Exception {
        List<Resultado> resultados = new ArrayList<>();
        for (int n : tamanos) resultados.add(modelo.simular(n, f, m));
        vista.mostrarTabla(nombre, resultados, teorica);
        vista.graficarHistograma(nombre, f, resultados);
    }
}
