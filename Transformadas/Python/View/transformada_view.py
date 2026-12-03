import matplotlib.pyplot as plt
import pandas as pd
from pathlib import Path

class TransformadaView:
    def __init__(self, carpeta="Resultados"):
        self.out=Path(carpeta)
        self.out.mkdir(exist_ok=True)

    def mostrar_uniforme(self, u, media, varianza):
        plt.figure(figsize=(8,5))
        plt.hist(u,bins=30,density=True,edgecolor="black",alpha=.75,label="Muestra")
        plt.axhline(1,linestyle="--",label="Densidad teórica")
        plt.title("Distribución uniforme U(0,1)")
        plt.xlabel("U"); plt.ylabel("Densidad"); plt.legend(); plt.tight_layout()
        plt.savefig(self.out/"histograma_uniforme.png",dpi=150); plt.close()

    def mostrar_exponencial(self, x, lam, media, varianza):
        import numpy as np
        xgrid=np.linspace(0,max(x),500)
        plt.figure(figsize=(8,5))
        plt.hist(x,bins=40,density=True,edgecolor="black",alpha=.7,label="Histograma")
        plt.plot(xgrid,lam*np.exp(-lam*xgrid),label="Densidad teórica")
        plt.title(f"Distribución exponencial λ={lam}")
        plt.xlabel("X"); plt.ylabel("Densidad"); plt.legend(); plt.tight_layout()
        plt.savefig(self.out/f"histograma_exponencial_{lam}.png",dpi=150); plt.close()

    def comparacion(self, muestras):
        import numpy as np
        plt.figure(figsize=(8,5))
        for lam,x in muestras.items():
            plt.hist(x,bins=40,density=True,alpha=.35,label=f"λ={lam}")
        plt.title("Comparación de distribuciones exponenciales")
        plt.xlabel("X"); plt.ylabel("Densidad"); plt.legend(); plt.tight_layout()
        plt.savefig(self.out/"comparacion_lambda.png",dpi=150); plt.close()

    def guardar_csv(self, u, muestras, filas_resumen):
        datos={"U":u}
        datos.update({f"X_lambda_{lam:.1f}":x for lam,x in muestras.items()})
        pd.DataFrame(datos).to_csv(self.out/"muestras.csv",index=False,float_format="%.8f")
        pd.DataFrame(filas_resumen).to_csv(self.out/"resumen_estadistico.csv",index=False,float_format="%.8f")
