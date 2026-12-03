package View;
import Model.TransformadaModel;
import java.io.*;
import java.util.*;

public class TransformadaView {
    private final File resultados;

    public TransformadaView(String carpeta) {
        resultados = new File(carpeta);
        resultados.mkdirs();
    }

    public void guardarResultados(double[] u, double[] tasas, double[][] muestras) throws IOException {
        try (PrintWriter p = new PrintWriter(new File(resultados, "muestras.csv"))) {
            p.print("U");
            for (double lambda : tasas) p.printf(Locale.US, ",X_lambda_%.1f", lambda);
            p.println();
            for (int i = 0; i < u.length; i++) {
                p.printf(Locale.US, "%.8f", u[i]);
                for (double[] muestra : muestras) p.printf(Locale.US, ",%.8f", muestra[i]);
                p.println();
            }
        }

        try (PrintWriter p = new PrintWriter(new File(resultados, "resumen_estadistico.csv"))) {
            p.println("distribucion,lambda,media_teorica,media_experimental,varianza_teorica,varianza_experimental,error_media_pct,error_varianza_pct");
            double mediaU = TransformadaModel.media(u), varU = TransformadaModel.varianza(u);
            imprimirFilaCsv(p, "Uniforme", "", 0.5, mediaU, 1.0 / 12, varU);
            for (int i = 0; i < tasas.length; i++) {
                double lambda = tasas[i];
                imprimirFilaCsv(p, "Exponencial", String.format(Locale.US, "%.1f", lambda),
                    1 / lambda, TransformadaModel.media(muestras[i]),
                    1 / (lambda * lambda), TransformadaModel.varianza(muestras[i]));
            }
        }

        mostrarConsola(u, tasas, muestras);
        System.out.println("\nCSV guardados en " + resultados.getPath() + "/: muestras.csv y resumen_estadistico.csv.");
        System.out.println("Las gráficas se generan con la implementación Python.");
    }

    private void imprimirFilaCsv(PrintWriter p, String distribucion, String lambda,
            double mediaTeorica, double mediaExperimental,
            double varianzaTeorica, double varianzaExperimental) {
        double errorMedia = Math.abs(mediaExperimental - mediaTeorica) / mediaTeorica * 100;
        double errorVarianza = Math.abs(varianzaExperimental - varianzaTeorica) / varianzaTeorica * 100;
        p.printf(Locale.US, "%s,%s,%.8f,%.8f,%.8f,%.8f,%.8f,%.8f%n",
            distribucion, lambda, mediaTeorica, mediaExperimental, varianzaTeorica,
            varianzaExperimental, errorMedia, errorVarianza);
    }

    private void mostrarConsola(double[] u, double[] tasas, double[][] muestras) {
        String[] encabezados = {"Distribución", "λ", "Media teórica", "Media exp.", "Var. teórica", "Var. exp.", "Error media %", "Error var. %"};
        List<String[]> filas = new ArrayList<>();
        double mediaU = TransformadaModel.media(u), varU = TransformadaModel.varianza(u);
        filas.add(fila("Uniforme", "—", 0.5, mediaU, 1.0 / 12, varU));
        for (int i = 0; i < tasas.length; i++) {
            double lambda = tasas[i];
            filas.add(fila("Exponencial", String.format(Locale.US, "%.1f", lambda), 1 / lambda,
                TransformadaModel.media(muestras[i]), 1 / (lambda * lambda), TransformadaModel.varianza(muestras[i])));
        }

        System.out.println("RESUMEN ESTADÍSTICO — " + String.format(Locale.US, "%,d", u.length) + " valores por muestra");
        imprimirTabla(encabezados, filas);
        System.out.println("\nPRIMEROS 10 VALORES DE CADA MUESTRA");
        String[] cabeceraMuestras = new String[2 + tasas.length];
        cabeceraMuestras[0] = "i"; cabeceraMuestras[1] = "U";
        for (int j = 0; j < tasas.length; j++) cabeceraMuestras[j + 2] = String.format(Locale.US, "X (λ=%.1f)", tasas[j]);
        List<String[]> primeras = new ArrayList<>();
        for (int i = 0; i < Math.min(10, u.length); i++) {
            String[] fila = new String[cabeceraMuestras.length];
            fila[0] = Integer.toString(i + 1); fila[1] = String.format(Locale.US, "%.6f", u[i]);
            for (int j = 0; j < tasas.length; j++) fila[j + 2] = String.format(Locale.US, "%.6f", muestras[j][i]);
            primeras.add(fila);
        }
        imprimirTabla(cabeceraMuestras, primeras);
    }

    private String[] fila(String distribucion, String lambda, double mediaTeorica,
            double mediaExperimental, double varianzaTeorica, double varianzaExperimental) {
        return new String[]{distribucion, lambda,
            String.format(Locale.US, "%.5f", mediaTeorica), String.format(Locale.US, "%.5f", mediaExperimental),
            String.format(Locale.US, "%.5f", varianzaTeorica), String.format(Locale.US, "%.5f", varianzaExperimental),
            String.format(Locale.US, "%.4f", Math.abs(mediaExperimental - mediaTeorica) / mediaTeorica * 100),
            String.format(Locale.US, "%.4f", Math.abs(varianzaExperimental - varianzaTeorica) / varianzaTeorica * 100)};
    }

    private void imprimirTabla(String[] encabezados, List<String[]> filas) {
        int[] anchos = new int[encabezados.length];
        for (int i = 0; i < encabezados.length; i++) anchos[i] = encabezados[i].length();
        for (String[] fila : filas) for (int i = 0; i < fila.length; i++) anchos[i] = Math.max(anchos[i], fila[i].length());
        imprimirBorde(anchos);
        imprimirFilaTabla(encabezados, anchos);
        imprimirBorde(anchos);
        for (String[] fila : filas) imprimirFilaTabla(fila, anchos);
        imprimirBorde(anchos);
    }

    private void imprimirFilaTabla(String[] fila, int[] anchos) {
        System.out.print("| ");
        for (int i = 0; i < fila.length; i++) System.out.printf("%-" + anchos[i] + "s | ", fila[i]);
        System.out.println();
    }

    private void imprimirBorde(int[] anchos) {
        System.out.print("+");
        for (int ancho : anchos) System.out.print("-".repeat(ancho + 2) + "+");
        System.out.println();
    }
}
