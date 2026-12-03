"""Salida de consola, tablas TXT y gráficas PNG."""
from pathlib import Path
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import numpy as np


class Vista:
    def __init__(self, directorio: Path):
        self.directorio = Path(directorio)
        self.directorio.mkdir(parents=True, exist_ok=True)

    @staticmethod
    def _slug(nombre: str) -> str:
        return nombre.lower().replace("²", "2").replace(" ", "_")

    def mostrar_tabla(self, titulo: str, resultados, eficiencia_teorica: float):
        filas = [f"{titulo}\nN\tAceptados\tRechazados\tEficiencia (%)\tTeórica (%)"]
        print(f"\n{titulo}")
        print(f"{'N':>8} {'Aceptados':>12} {'Rechazados':>12} {'Eficiencia (%)':>18} {'Teórica (%)':>14}")
        for r in resultados:
            fila = f"{r.n}\t{len(r.aceptados)}\t{len(r.rechazados)}\t{r.eficiencia:.2f}\t{eficiencia_teorica:.2f}"
            filas.append(fila)
            print(f"{r.n:>8} {len(r.aceptados):>12} {len(r.rechazados):>12} {r.eficiencia:>18.2f} {eficiencia_teorica:>14.2f}")
        (self.directorio / f"python_tabla_{self._slug(titulo)}.txt").write_text("\n".join(filas) + "\n", encoding="utf-8")

    def graficar_histograma(self, nombre: str, f, resultados):
        fig, ejes = plt.subplots(1, 3, figsize=(15, 4.5), sharey=True, constrained_layout=True)
        x = np.linspace(0, 1, 200)
        for ax, resultado in zip(ejes, resultados):
            ax.hist(resultado.aceptados, bins=20, range=(0, 1), density=True,
                    alpha=0.65, color="#4C91C6", edgecolor="white", label="Aceptados")
            ax.plot(x, f(x), color="#D64545", linewidth=2, label="f(x)")
            ax.set(title=f"N = {resultado.n}", xlabel="x", xlim=(0, 1))
            ax.grid(alpha=0.2)
        ejes[0].set_ylabel("Densidad")
        ejes[0].legend()
        fig.suptitle(f"Python - Histograma de aceptados: {nombre}")
        fig.savefig(self.directorio / f"python_histograma_{self._slug(nombre)}.png", dpi=150)
        plt.close(fig)
        self.graficar_dispersion(nombre, resultados[0])

    def graficar_dispersion(self, nombre: str, resultado):
        fig, ax = plt.subplots(figsize=(7, 5), constrained_layout=True)
        ax.scatter(resultado.aceptados, resultado.u_aceptados, s=10, alpha=0.55, label="Aceptados", color="#288F50")
        ax.scatter(resultado.rechazados, resultado.u_rechazados, s=10, alpha=0.55, label="Rechazados", color="#D24B41")
        ax.set(title=f"Python - Aceptados y rechazados: {nombre} (N = {resultado.n})", xlabel="X", ylabel="U", xlim=(0, 1), ylim=(0, 1))
        ax.grid(alpha=0.2)
        ax.legend()
        fig.savefig(self.directorio / f"python_dispersion_{self._slug(nombre)}.png", dpi=150)
        plt.close(fig)
