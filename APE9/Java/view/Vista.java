package view;

import model.Resultado;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.LegendItem;
import org.jfree.chart.LegendItemCollection;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CombinedDomainXYPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.StandardXYBarPainter;
import org.jfree.chart.renderer.xy.XYBarRenderer;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYBarDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import java.awt.Color;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.function.DoubleUnaryOperator;

/** Imprime tablas y guarda las gráficas Java. */
public class Vista {
    private static final Color COLOR_BARRAS = new Color(245, 160, 45);
    private static final Color COLOR_CURVA = new Color(90, 65, 155);

    private final Path salida;

    public Vista(Path salida) throws IOException {
        this.salida = salida;
        Files.createDirectories(salida);
    }

    public void mostrarTabla(String nombre, List<Resultado> resultados, double teorica) throws IOException {
        StringBuilder tabla = new StringBuilder("Java - ").append(nombre)
                .append("\nN\tAceptados\tRechazados\tEficiencia (%)\tTeórica (%)\n");
        System.out.println("\nJava - " + nombre);
        System.out.printf("%-8s %-12s %-12s %-18s %-14s%n",
                "N", "Aceptados", "Rechazados", "Eficiencia (%)", "Teórica (%)");

        for (Resultado r : resultados) {
            String fila = String.format(Locale.US, "%d\t%d\t%d\t%.2f\t%.2f%n",
                    r.getN(), r.getAceptados().size(), r.getRechazados().size(),
                    r.getEficiencia(), teorica);
            tabla.append(fila);
            System.out.printf(Locale.US, "%-8d %-12d %-12d %-18.2f %-14.2f%n",
                    r.getN(), r.getAceptados().size(), r.getRechazados().size(),
                    r.getEficiencia(), teorica);
        }
        Files.writeString(salida.resolve("java_tabla_" + slug(nombre) + ".txt"),
                tabla, StandardCharsets.UTF_8);
    }

    public void graficarHistograma(String nombre, DoubleUnaryOperator f,
                                    List<Resultado> resultados) throws IOException {
        if (resultados.isEmpty()) return;

        NumberAxis ejeX = new NumberAxis("X");
        ejeX.setRange(0.0, 1.0);
        CombinedDomainXYPlot graficos = new CombinedDomainXYPlot(ejeX);
        for (Resultado resultado : resultados) {
            int bins = 20;
            int[] conteos = new int[bins];
            for (double x : resultado.getAceptados()) {
                conteos[Math.min(bins - 1, (int) (x * bins))]++;
            }

            XYSeries barras = new XYSeries("Aceptados");
            for (int i = 0; i < bins; i++) {
                double densidad = resultado.getAceptados().isEmpty() ? 0
                        : conteos[i] * bins / (double) resultado.getAceptados().size();
                barras.add((i + 0.5) / bins, densidad);
            }

            XYBarRenderer rendererBarras = new XYBarRenderer(0.0);
            rendererBarras.setBarPainter(new StandardXYBarPainter());
            rendererBarras.setShadowVisible(false);
            rendererBarras.setDrawBarOutline(true);
            rendererBarras.setSeriesPaint(0, COLOR_BARRAS);
            rendererBarras.setSeriesOutlinePaint(0, Color.WHITE);

            XYPlot panel = new XYPlot(
                    new XYBarDataset(new XYSeriesCollection(barras), 1.0 / bins),
                    null, new NumberAxis("Densidad (N=" + resultado.getN() + ")"),
                    rendererBarras);

            XYSeries curva = new XYSeries("f(x)");
            for (int i = 0; i <= 200; i++) {
                double x = i / 200.0;
                curva.add(x, f.applyAsDouble(x));
            }
            XYLineAndShapeRenderer linea = new XYLineAndShapeRenderer(true, false);
            linea.setSeriesPaint(0, COLOR_CURVA);
            linea.setSeriesStroke(0, new java.awt.BasicStroke(2.2f));
            panel.setDataset(1, new XYSeriesCollection(curva));
            panel.setRenderer(1, linea);
            graficos.add(panel, 1);
        }

        LegendItemCollection leyenda = new LegendItemCollection();
        leyenda.add(new LegendItem("Aceptados", COLOR_BARRAS));
        leyenda.add(new LegendItem("f(x)", COLOR_CURVA));
        graficos.setFixedLegendItems(leyenda);

        JFreeChart histograma = new JFreeChart("Java - Histograma " + nombre,
                JFreeChart.DEFAULT_TITLE_FONT, graficos, true);
        ChartUtils.saveChartAsPNG(salida.resolve("java_histograma_" + slug(nombre) + ".png").toFile(),
                histograma, 1100, 900);
        graficarDispersion(nombre, resultados.get(0));
    }

    private void graficarDispersion(String nombre, Resultado resultado) throws IOException {
        XYSeries aceptados = new XYSeries("Aceptados");
        XYSeries rechazados = new XYSeries("Rechazados");
        for (int i = 0; i < resultado.getAceptados().size(); i++) {
            aceptados.add(resultado.getAceptados().get(i), resultado.getuAceptados().get(i));
        }
        for (int i = 0; i < resultado.getRechazados().size(); i++) {
            rechazados.add(resultado.getRechazados().get(i), resultado.getuRechazados().get(i));
        }

        XYSeriesCollection datos = new XYSeriesCollection();
        datos.addSeries(aceptados);
        datos.addSeries(rechazados);
        JFreeChart dispersion = ChartFactory.createScatterPlot(
                "Java - Aceptados y rechazados " + nombre, "X", "U", datos,
                PlotOrientation.VERTICAL, true, false, false);
        XYPlot plot = dispersion.getXYPlot();
        plot.getRenderer().setSeriesPaint(0, new Color(35, 135, 100));
        plot.getRenderer().setSeriesPaint(1, new Color(135, 75, 170));
        plot.getRenderer().setSeriesShape(0, new java.awt.geom.Ellipse2D.Double(-1.5, -1.5, 3, 3));
        plot.getRenderer().setSeriesShape(1, new java.awt.geom.Ellipse2D.Double(-1.5, -1.5, 3, 3));
        plot.setBackgroundPaint(Color.WHITE);
        plot.setDomainGridlinePaint(new Color(220, 220, 220));
        plot.setRangeGridlinePaint(new Color(220, 220, 220));
        plot.getDomainAxis().setRange(0.0, 1.0);
        plot.getRangeAxis().setRange(0.0, 1.0);
        ChartUtils.saveChartAsPNG(salida.resolve("java_dispersion_" + slug(nombre) + ".png").toFile(),
                dispersion, 900, 650);
    }

    private String slug(String nombre) {
        return nombre.toLowerCase(Locale.ROOT).replace("²", "2")
                .replaceAll("[^a-z0-9]+", "_").replaceAll("(^_|_$)", "");
    }
}
