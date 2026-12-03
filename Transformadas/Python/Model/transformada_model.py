import numpy as np

class TransformadaModel:
    def __init__(self, n=10000, seed=42, tasas=(0.5, 1.0, 2.0)):
        self.n=n
        self.rng=np.random.default_rng(seed)
        self.tasas=tasas
        self.u=self.rng.random(n)

    def uniforme(self):
        return self.u

    def exponencial(self, lam):
        if lam <= 0:
            raise ValueError("λ debe ser mayor que cero.")
        return -np.log(1-self.u)/lam

    @staticmethod
    def estadisticas(datos):
        return float(np.mean(datos)), float(np.var(datos, ddof=1))
