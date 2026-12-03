from Model.transformada_model import TransformadaModel
from View.transformada_view import TransformadaView
import pandas as pd

def imprimir_tabla(encabezados, filas):
    anchos = [max(len(str(encabezados[i])), *(len(str(fila[i])) for fila in filas)) for i in range(len(encabezados))]
    separador = "+-" + "-+-".join("-" * ancho for ancho in anchos) + "-+"
    print(separador)
    print("| " + " | ".join(str(valor).ljust(anchos[i]) for i, valor in enumerate(encabezados)) + " |")
    print(separador)
    for fila in filas:
        print("| " + " | ".join(str(valor).ljust(anchos[i]) for i, valor in enumerate(fila)) + " |")
    print(separador)

def main():
    model=TransformadaModel()
    view=TransformadaView()

    u=model.uniforme()
    mu,vu=model.estadisticas(u)
    view.mostrar_uniforme(u,mu,vu)
    muestras={}
    filas_resumen=[{
      "distribucion":"Uniforme", "lambda":"",
      "media_teorica":0.5,"media_experimental":mu,
      "varianza_teorica":1/12,"varianza_experimental":vu,
      "error_media_pct":abs(mu-0.5)/0.5*100,
      "error_varianza_pct":abs(vu-1/12)/(1/12)*100
    }]
    for lam in model.tasas:
        x=model.exponencial(lam); muestras[lam]=x
        mx,vx=model.estadisticas(x); view.mostrar_exponencial(x,lam,mx,vx)
        mt=1/lam; vt=1/(lam**2)
        filas_resumen.append({
          "distribucion":"Exponencial", "lambda":lam,
          "media_teorica":mt,"media_experimental":mx,
          "varianza_teorica":vt,"varianza_experimental":vx,
          "error_media_pct":abs(mx-mt)/mt*100,
          "error_varianza_pct":abs(vx-vt)/vt*100
        })
    view.comparacion(muestras)
    view.guardar_csv(u, muestras, filas_resumen)

    print(f"\nRESUMEN ESTADÍSTICO — {len(u):,} valores por muestra")
    encabezados=["Distribución","λ","Media teórica","Media exp.","Var. teórica","Var. exp.","Error media %","Error var. %"]
    filas=[]
    for fila in filas_resumen:
        filas.append([
            fila["distribucion"], "—" if fila["lambda"]=="" else f"{fila['lambda']:.1f}",
            f"{fila['media_teorica']:.5f}",f"{fila['media_experimental']:.5f}",
            f"{fila['varianza_teorica']:.5f}",f"{fila['varianza_experimental']:.5f}",
            f"{fila['error_media_pct']:.4f}",f"{fila['error_varianza_pct']:.4f}"
        ])
    imprimir_tabla(encabezados,filas)

    print("\nPRIMEROS 10 VALORES DE CADA MUESTRA")
    tasas=model.tasas
    imprimir_tabla(["i","U"]+[f"X (λ={lam:.1f})" for lam in tasas],[
        [i+1,f"{u[i]:.6f}"]+[f"{muestras[lam][i]:.6f}" for lam in tasas]
        for i in range(min(10,len(u)))
    ])
    print("\nArchivos CSV y gráficas guardados en Resultados/.")

if __name__=="__main__":
    main()
