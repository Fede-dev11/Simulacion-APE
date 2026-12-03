# Práctica 8: Transformada Inversa

Proyecto de la asignatura **Simulación**, Unidad 2: generación de variables aleatorias mediante el método de Transformada Inversa. Incluye una implementación en Python y otra en Java para generar una muestra uniforme, transformarla en muestras exponenciales y contrastar sus estadísticas con los valores teóricos.

## Problema y objetivo

La práctica solicita generar 10 000 valores pseudoaleatorios uniformes `U(0,1)` y convertirlos en variables exponenciales para las tasas `λ = 0.5`, `1.0` y `2.0`. El objetivo es comprender cómo se obtiene una distribución objetivo a partir de una muestra uniforme y comparar los resultados experimentales con las propiedades teóricas.

La distribución exponencial tiene función acumulada `F(x) = 1 - e^(-λx)`. Al despejar `x` en `u = F(x)`, se obtiene la transformación inversa:

```text
X = -ln(1 - U) / λ, con λ > 0
```

Para cada tasa, la media teórica es `1/λ` y la varianza teórica es `1/λ²`. Para la uniforme `U(0,1)`, la media teórica es `0.5` y la varianza teórica es `1/12`.

## Metodología implementada

1. Se generan 10 000 valores uniformes usando la semilla `42`.
2. Se calcula la media y la varianza muestrales de la uniforme.
3. Se aplica la transformada inversa a cada valor de `U` para `λ = 0.5`, `1.0` y `2.0`. El programa valida que `λ` sea positivo.
4. Se calculan medias, varianzas y errores porcentuales absolutos respecto de los valores teóricos.
5. Se guardan las muestras y el resumen en CSV. La consola muestra el resumen estadístico y los primeros diez valores en tablas.
6. Python genera el histograma uniforme, los histogramas exponenciales con sus curvas teóricas y una gráfica comparativa de las tasas.

La varianza reportada es muestral y usa denominador `N - 1`. Python y Java emplean generadores pseudoaleatorios diferentes; por eso sus muestras y resultados experimentales pueden diferir aunque ambos usen semilla `42`.

## Organización del proyecto

```text
Transformadas/
├── Python/
│   ├── Model/
│   │   ├── __init__.py
│   │   └── transformada_model.py    # genera U y X; calcula estadísticas
│   ├── View/
│   │   ├── __init__.py
│   │   └── transformada_view.py     # crea gráficas y guarda los CSV
│   ├── main.py                      # coordina la ejecución Python
│   └── Resultados/                  # CSV y gráficas de Python
├── Java/
│   ├── Model/
│   │   └── TransformadaModel.java  # genera U y X; calcula estadísticas
│   ├── View/
│   │   └── TransformadaView.java   # tablas de consola y exportación CSV
│   ├── Main.java                    # punto de entrada Java
│   └── Resultados/                  # CSV de Java
├── requirements.txt                # dependencias Python
└── README.md
```

La organización separa los cálculos del modelo y la presentación/exportación de la vista, con un punto de entrada por lenguaje. Se mantiene sencilla porque la práctica no requiere interfaces gráficas, servidores ni bases de datos. Python se encarga de las figuras solicitadas; Java presenta los datos en consola y produce los CSV.

## Tecnologías

- **Python 3 y NumPy:** generación pseudoaleatoria y operaciones numéricas.
- **Pandas:** escritura de muestras y estadísticas en CSV.
- **Matplotlib:** histogramas y curvas teóricas.
- **Java JDK 21:** implementación de la simulación y exportación CSV con la biblioteca estándar.
- **Entorno virtual de Python (`venv`):** mantiene las dependencias del proyecto separadas de otros programas.

Las dependencias Python están listadas en [requirements.txt](requirements.txt). No se usa una biblioteca Java externa para CSV.

## Ejecución

Abre la terminal en la carpeta raíz del proyecto, donde están `Python/`, `Java/` y este README.

### Python: crear entorno e instalar dependencias

En Linux o macOS:

```bash
python3 -m venv .venv
source .venv/bin/activate
python -m pip install -r requirements.txt
cd Python
python main.py
```

En Windows PowerShell:

```powershell
py -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
cd Python
python main.py
```

La creación del entorno y la instalación solo se hacen la primera vez. Después, abre una terminal nueva, activa `.venv`, entra a `Python/` y ejecuta `python main.py`.

### Java: compilar y ejecutar

Desde la carpeta raíz:

```bash
cd Java
javac Model/TransformadaModel.java View/TransformadaView.java Main.java
java Main
```

También funciona en PowerShell o CMD si el JDK está en el `PATH`. Ejecuta Java desde `Java/` para que los archivos aparezcan en `Java/Resultados/`.

## Archivos de salida

Cada implementación escribe dos archivos en su propia carpeta `Resultados/`:

- **`muestras.csv`:** una fila por observación, con las columnas `U`, `X_lambda_0.5`, `X_lambda_1.0` y `X_lambda_2.0`.
- **`resumen_estadistico.csv`:** media y varianza teóricas y experimentales y sus errores porcentuales. Incluye una fila para la muestra uniforme y una por cada tasa exponencial.

Python genera además cinco imágenes:

- `histograma_uniforme.png`.
- `histograma_exponencial_0.5.png`, `histograma_exponencial_1.0.png` y `histograma_exponencial_2.0.png`, cada una con la densidad teórica.
- `comparacion_lambda.png`, que permite comparar las muestras exponenciales.

La carpeta de salida es relativa al directorio desde donde se ejecuta el programa. Por eso se recomienda seguir los comandos anteriores: ejecutar Python desde `Python/` y Java desde `Java/`.


## Problemas técnicos frecuentes

- **`ModuleNotFoundError` para NumPy, Matplotlib o Pandas:** activa el entorno virtual y ejecuta `python -m pip install -r requirements.txt` desde la raíz. Usa el mismo comando `python` para instalar y ejecutar.
- **`python` o `python3` no se reconoce:** instala Python y asegúrate de incluirlo en el `PATH`; en Windows también puedes usar `py`.
- **`javac` o `java` no se reconoce:** instala un JDK y configura su carpeta `bin` en el `PATH`. Comprueba con `java -version` y `javac -version`.
- **Los resultados aparecen en otra carpeta:** las rutas `Resultados/` son relativas al directorio actual. Ejecuta Python desde `Python/` y Java desde `Java/`, como muestran los comandos.
- **Los CSV de Python y Java no contienen los mismos valores:** es normal; ambos programas usan semilla `42`, pero NumPy y `java.util.Random` implementan generadores distintos.


