# APE 10 — Análisis y generación de distribuciones de probabilidad

## Contexto y problemática

En un sistema informático hay eventos cuyo resultado no se conoce con certeza: cantidad de solicitudes que llegan a un servidor, tiempo entre solicitudes, duración de tareas, proporción de uso de recursos o variación de mediciones. Para simular estos fenómenos se necesitan modelos probabilísticos y un mecanismo que genere valores con el comportamiento del modelo elegido.

Esta práctica implementa nueve distribuciones y genera 10 000 observaciones para cada una. El programa compara la media, varianza y desviación estándar experimentales con sus valores teóricos, y representa la muestra junto con la función teórica de densidad o masa. El uso de una semilla reproducible permite repetir la simulación y revisar los mismos resultados.

Las distribuciones implementadas son uniforme, beta, Erlang, triangular, exponencial, gamma, Poisson, Johnson SB y normal.

## Arquitectura

El proyecto separa el modelo probabilístico, la generación, el cálculo estadístico, la coordinación y la presentación:

```text
Main
 ├── Escenario ── parámetros, cantidad de muestras y semilla
 ├── SimulationController
 │    ├── DistributionFactory ── crea la distribución solicitada
 │    ├── GeneratorStrategy ── genera muestras con la estrategia seleccionada
 │    └── StatisticsService ── calcula estadísticas y errores
 ├── ConsoleView ── tabla de resultados
 └── GraphicsView ── histogramas y curvas teóricas
```

### ¿Por qué se usa Factory?

`DistributionFactory` centraliza la creación de distribuciones a partir de un nombre y sus parámetros. Así, el controlador no necesita conocer los constructores de cada distribución. Para añadir una distribución, se implementa su clase y se registra en `Factory/distribution_factory.py`.

### ¿Por qué se usa Strategy?

`GeneratorStrategy` define una interfaz común para los generadores. `TInverseGenerator` implementa el método de transformación inversa y es el que usa actualmente `Main.py`. `AcceptanceRejectionGenerator` es una estrategia alternativa disponible para distribuciones continuas; su implementación no admite Poisson. Johnson SB también contiene su generador específico por aceptación-rechazo. Esta separación permite cambiar el generador en `Main.py` sin reescribir el controlador.

## Estructura del proyecto

| Archivo o clase | Responsabilidad | Qué cambiar y dónde |
|---|---|---|
| `Main.py` — `main()` | Construye escenario, generador, servicios, controlador y vistas. Inicia el programa. | Para seleccionar otro generador, cambia `TInverseGenerator()` por la estrategia deseada. |
| `Model/Escenario/escenario.py` — `Escenario` | Define `n=10_000`, semilla base `42` y parámetros de cada distribución. | Cambia el tamaño de muestra en `n`, la semilla en `seed` y los parámetros en `distributions`. |
| `Model/distribution.py` — `Distribution` | Contrato base de una distribución: nombre, transformación inversa, PDF/PMF, media y varianza teóricas. | Al crear otra distribución, implementa los métodos abstractos definidos aquí. |
| `Factory/distribution_factory.py` — `DistributionFactory` | Mapea nombres a clases y construye las instancias. | Registra aquí cada nueva distribución y usa la misma clave que en `Escenario.distributions`. |
| `Controller/controller.py` — `SimulationController`, `SimulationOutput` | Recorre el escenario, genera muestras, calcula estadísticas y agrupa los resultados. | Cambia la coordinación del flujo de simulación o la información que entrega a las vistas. |
| `Service/generator_strategy.py` — `GeneratorStrategy` | Interfaz común para las estrategias de generación. | Implementa aquí el contrato `generate()` para agregar otro método. |
| `Service/T_inverse_generator.py` — `TInverseGenerator` | Genera uniformes reproducibles y aplica `inverse_transform()`. Es el método activo en `Main.py`. | Modifica el procedimiento de transformación inversa o la gestión de semillas. |
| `Service/acceptance_rejection.py` — `AcceptanceRejectionGenerator` | Generador alternativo por aceptación-rechazo para distribuciones continuas. | Modifica soporte, envolvente y regla de aceptación. Actualmente no acepta Poisson. |
| `Service/statistics_service.py` — `StatisticsService`, `StatisticsResult` | Calcula medias, varianzas muestrales, desviaciones estándar y errores porcentuales. La varianza experimental usa `ddof=1`. | Añade o cambia medidas y métricas de comparación aquí. |
| `Views/console_view.py` — `ConsoleView` | Imprime en consola la tabla comparativa. | Cambia columnas, etiquetas y formato numérico aquí. |
| `Views/graphics_view.py` — `GraphicsView` | Dibuja histogramas, PDF/PMF y medias teórica y experimental. Puede guardar PNG si se proporciona `save_dir`. | Cambia colores, títulos, ejes, bins, leyendas o guardado de gráficos aquí. |
| `requirements.txt` | Lista las dependencias de Python. | Agrega aquí los paquetes externos nuevos que requiera el proyecto. |

### Clases de distribuciones

Cada clase contiene la transformación para generar muestras, su función de densidad o masa y las medidas teóricas. Para modificar parámetros, revisa también `Model/Escenario/escenario.py`.

| Clase | Parámetros del escenario | Qué representa y dónde ajustar |
|---|---|---|
| `DistribucionUniforme` — `Model/Distribuciones/uniforme.py` | `limite_inferior`, `limite_superior` | Valores equiprobables dentro de un intervalo; cambia límites en `Escenario`. |
| `DistribucionBeta` — `Model/Distribuciones/beta.py` | `alfa`, `beta` | Variable continua acotada entre 0 y 1; cambia forma mediante alfa y beta. |
| `ErlangDistribution` — `Model/Distribuciones/erlang.py` | `k`, `lam` | Suma de k tiempos exponenciales; k es entero positivo y lambda es la tasa. |
| `TriangularDistribution` — `Model/Distribuciones/triangular.py` | `a`, `c`, `b` | Mínimo, moda y máximo; deben cumplir `a < c < b`. |
| `ExponentialDistribution` — `Model/Distribuciones/exponencial.py` | `lam` | Tiempo entre eventos con tasa constante; lambda debe ser positiva. |
| `GammaDistribution` — `Model/Distribuciones/gamma.py` | `k`, `lam` | Variable positiva con forma y tasa; cambia k y lambda en el escenario. |
| `PoissonDistribution` — `Model/Distribuciones/poisson.py` | `lam` | Conteo de eventos por intervalo; lambda es el número promedio esperado. |
| `JohnsonDistribution` — `Model/Distribuciones/johnson.py` | `a`, `b` | Johnson SB para variables acotadas y asimétricas; b debe ser positivo. Incluye método propio de aceptación-rechazo. |
| `NormalDistribution` — `Model/Distribuciones/normal.py` | `mu`, `sigma` | Distribución normal; sigma debe ser positiva. |

## Dependencias

Las dependencias externas se encuentran en `requirements.txt`:

| Paquete | Uso |
|---|---|
| NumPy | Arreglos, números pseudoaleatorios y operaciones numéricas. |
| SciPy | Distribuciones estadísticas, cuantiles y funciones especiales. |
| Matplotlib | Histogramas y gráficos de las distribuciones. |
| Pandas | Incluida para organización y procesamiento tabular de datos. |

También se necesita Python 3.10 o posterior. El código usa anotaciones de tipos modernas, por ejemplo `dict[str, ...]`.

## Instalación y ejecución en Linux

### 1. Instalar Python y herramientas de entorno virtual

En Ubuntu o Debian:

```bash
sudo apt update
sudo apt install python3 python3-venv python3-pip
```

En Fedora:

```bash
sudo dnf install python3 python3-pip
```

### 2. Abrir la carpeta del proyecto

Ubícate en la carpeta donde se encuentra `Main.py`:

```bash
cd /ruta/a/APE10
```

### 3. Crear y activar el entorno virtual

```bash
python3 -m venv .venv
source .venv/bin/activate
```

Si la terminal indica que el entorno está activo, normalmente verás `(.venv)` al inicio de la línea.

### 4. Instalar dependencias

```bash
python -m pip install --upgrade pip
python -m pip install -r requirements.txt
```

### 5. Ejecutar la simulación

```bash
python Main.py
```

El programa imprime la tabla estadística y abre las ventanas de gráficos de Matplotlib. Para ver las ventanas se necesita una sesión gráfica de Linux. Al terminar:

```bash
deactivate
```

### Volver a ejecutar posteriormente

Desde la carpeta del proyecto:

```bash
source .venv/bin/activate
python Main.py
```

## Reproducibilidad y resultados

Los valores iniciales están en `Model/Escenario/escenario.py`: 10 000 muestras y semilla base 42. El controlador suma el índice de cada distribución a la semilla base, de modo que cada distribución usa una secuencia reproducible diferente. Para cambiar estos valores, modifica `n` o `seed` en `Escenario`.

La tabla de consola incluye media y varianza teóricas y experimentales, desviación estándar y errores porcentuales. Los gráficos se muestran en pantalla por defecto. Para guardarlos como archivos PNG, llama a `GraphicsView.render(outputs, save_dir="resultados", show=False)` desde el flujo principal.
