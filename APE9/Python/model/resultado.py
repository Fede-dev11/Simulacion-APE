"""Contenedor de solo datos para una simulación."""
from dataclasses import dataclass
import numpy as np


@dataclass(frozen=True)
class Resultado:
    n: int
    aceptados: np.ndarray
    rechazados: np.ndarray
    u_aceptados: np.ndarray
    u_rechazados: np.ndarray

    @property
    def eficiencia(self) -> float:
        return 100.0 * len(self.aceptados) / self.n if self.n else 0.0
