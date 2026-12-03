"""Coordina modelo y vista."""
from pathlib import Path
from model.metodo_ar import MetodoAR
from view.vista import Vista


class Controlador:
    def __init__(self):
        self.modelo = MetodoAR(semilla=42)
        self.vista = Vista(Path(__file__).resolve().parents[1] / "salida")

    def ejecutar(self):
        distribuciones = [
            ("2x", lambda x: 2 * x, 2, 50.0),
            ("3x²", lambda x: 3 * x**2, 3, 100.0 / 3.0),
        ]
        tamanos = (1000, 5000, 10000)
        for nombre, f, m, teorica in distribuciones:
            resultados = [self.modelo.simular(n, f, m) for n in tamanos]
            self.vista.mostrar_tabla(nombre, resultados, teorica)
            self.vista.graficar_histograma(nombre, f, resultados)
