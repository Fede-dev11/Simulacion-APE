"""Algoritmo de aceptación-rechazo para una densidad sobre [0, 1]."""
import numpy as np
from .resultado import Resultado


class MetodoAR:
    def __init__(self, semilla: int = 42):
        self.rng = np.random.default_rng(semilla)

    def simular(self, n: int, f, m: float) -> Resultado:
        if n <= 0:
            raise ValueError("N debe ser mayor que cero")
        if m <= 0:
            raise ValueError("M debe ser mayor que cero")
        x = self.rng.random(n)
        u = self.rng.random(n)
        aceptada = u <= f(x) / m
        return Resultado(n, x[aceptada], x[~aceptada], u[aceptada], u[~aceptada])
