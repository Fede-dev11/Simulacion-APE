# APE9 – Método de aceptación-rechazo de Von Neumann

## ¿Qué problema resuelve?

El método de aceptación-rechazo permite generar valores aleatorios que sigan una distribución objetivo cuando es difícil muestrearla directamente. Para cada candidato `X`, uniforme en `[0, 1]`, se genera otro valor uniforme `U` y se acepta el candidato si:

```text
U ≤ f(X) / M
```

En esta práctica se comparan dos densidades:

- `f(x) = 2x`, con `M = 2` y eficiencia teórica del `50 %`.
- `f(x) = 3x²`, con `M = 3` y eficiencia teórica del `33,33 %`.

En ambos casos `g(x) = 1` en `[0, 1]`, por lo que el criterio se reduce respectivamente a `U ≤ X` y `U ≤ X²`. El programa mide qué proporción de candidatos se acepta y permite comparar la eficiencia observada con la teórica. También produce histogramas de los aceptados y gráficos de dispersión de candidatos aceptados y rechazados.

## ¿Para qué sirve?

Sirve para estudiar cómo se generan muestras de una distribución mediante simulación, observar el efecto de la función objetivo en la aceptación de candidatos y comparar resultados experimentales con los valores teóricos. Cada implementación ejecuta las dos distribuciones con `N = 1000`, `5000` y `10000`, usando semilla fija `42` para que sus resultados sean reproducibles en el mismo lenguaje y entorno.

## Estructura del proyecto

Las carpetas `Python/` y `Java/` contienen implementaciones independientes con la misma separación por responsabilidades (MVC): el modelo simula, el controlador coordina y la vista presenta y guarda los resultados.

```text
APE9/
├── README.md
├── Python/
│   ├── main.py
│   ├── requirements.txt
│   ├── controller/
│   │   └── controlador.py
│   ├── model/
│   │   ├── metodo_ar.py
│   │   └── resultado.py
│   ├── view/
│   │   └── vista.py
│   └── salida/
└── Java/
    ├── Main.java
    ├── pom.xml
    ├── controller/
    │   └── Controlador.java
    ├── model/
    │   ├── MetodoAR.java
    │   └── Resultado.java
    ├── view/
    │   └── Vista.java
    └── salida/
```

### Responsabilidad de las capas

- **Model (`model/`)**: ejecuta el algoritmo de aceptación-rechazo. `MetodoAR` genera candidatos y aplica el criterio; `Resultado` conserva aceptados, rechazados y sus valores `U`, además de la eficiencia.
- **View (`view/`)**: imprime las tablas y genera los archivos de salida. No decide qué distribuciones ni tamaños simular.
- **Controller (`controller/`)**: define las funciones, los valores de `M`, la semilla y los tamaños de muestra; coordina modelo y vista.
- **Main**: inicia el controlador.
- **`salida/`**: recibe las tablas `.txt` y gráficas `.png` generadas al ejecutar.

## Dependencias

### Python

- Python 3.9 o superior.
- NumPy (`numpy>=1.24`): generación de valores aleatorios y operaciones con arreglos.
- Matplotlib (`matplotlib>=3.7`): histogramas y gráficos de dispersión guardados como PNG. Se usa el modo no interactivo `Agg`; no hace falta abrir ventanas gráficas.

Las versiones están declaradas en `Python/requirements.txt`.

### Java

- JDK 11 o superior.
- Apache Maven.
- JFreeChart 1.5.4: creación y exportación de gráficos PNG. Maven descarga la dependencia indicada en `Java/pom.xml` al compilar.

## Cómo ejecutar

### Python

Desde la raíz del proyecto:

```bash
cd Python
python -m pip install -r requirements.txt
python main.py
```

Si tu sistema usa `python3` para Python 3, ejecuta `python3 -m pip ...` y `python3 main.py`.

### Java

Desde la raíz del proyecto:

```bash
mvn -pl Java compile exec:java
```

La primera ejecución requiere conexión a internet para que Maven descargue JFreeChart y los complementos Maven. También puedes abrir la carpeta `Java/` y ejecutar allí `mvn compile exec:java`. En Windows puedes usar `mvn.cmd` en lugar de `mvn`.

### Resolver los imports de JFreeChart en VS Code

Abre la carpeta raíz `APE9/` como workspace y asegúrate de tener instalada la extensión **Extension Pack for Java**. El `pom.xml` de la raíz incluye `Java/` como módulo Maven; cuando VS Code pregunte, importa el proyecto o selecciona **Java: Reload Projects** desde la paleta de comandos. Debes tener Maven disponible y conexión a internet para que se descargue JFreeChart 1.5.4. Después de la descarga, los imports `org.jfree...` de `Vista.java` deberían resolverse.

## Archivos generados

Cada lenguaje guarda sus resultados por separado:

```text
Python/salida/
Java/salida/
```

En cada carpeta se generan:

- Python guarda archivos con prefijo `python_` y Java usa `java_`, cada uno dentro de su propia carpeta `salida/`.
- `*_tabla_2x.txt` y `*_tabla_3x2.txt`: aceptados, rechazados y eficiencia para cada `N`.
- `*_histograma_2x.png` y `*_histograma_3x2.png`: aceptados con la curva de densidad y un panel por tamaño de muestra. Python usa tonos azules y rojos; Java usa tonos naranjas y morados.
- `*_dispersion_2x.png` y `*_dispersion_3x2.png`: aceptados y rechazados para `N = 1000`.

Los resultados de Python y Java deben ser parecidos en eficiencia, pero no necesariamente idénticos porque cada lenguaje usa un generador pseudoaleatorio distinto.
