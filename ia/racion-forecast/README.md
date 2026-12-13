# Ración | Pronóstico diario para comedores

Un comedor tiene 62 reservas para mañana y habrá un evento. ¿Qué pasa si una porción faltante cuesta el doble que una sobrante? Ración busca siete jornadas comparables y calcula cuántas porciones preparar. Muestra los antecedentes para que la persona encargada pueda revisar la sugerencia.

**Java 27 · Vecinos cercanos · Cuantiles empíricos · Evaluación de series temporales**

## Ejecutar dos escenarios

```sh
mvn verify
java -jar target/racion-forecast.jar comedor.csv 62 1 2
java -jar target/racion-forecast.jar comedor.csv 62 0 1
```

Los argumentos son el archivo, reservas de mañana, evento (1 o 0) y costo de faltar una porción frente a la unidad de costo por sobrante. El primer escenario sugiere 104 porciones y el segundo 74. Se modifican dos factores a la vez en esta comparación. Para aislar el efecto del evento conserva el costo en 2 en ambas ejecuciones.

## Qué se midió

[comedor.csv](comedor.csv) contiene 56 días ficticios y consecutivos. Se reservan 14 para el historial inicial. Cada uno de los otros 42 se predice con datos anteriores y se compara con repetir la demanda de siete días atrás. La validación sigue el principio de [origen temporal móvil](https://otexts.com/fpptr/tscv.html).

| Estrategia | Error absoluto medio en porciones | Excedentes | Faltantes | Costo relativo |
| --- | ---: | ---: | ---: | ---: |
| Vecinos y cuantiles | 5.00 | 121 | 89 | 299 |
| Mismo día de la semana previa | 12.14 | 262 | 248 | 758 |

El costo del primer escenario es excedentes más dos veces los faltantes. El ejemplo se diseñó con un efecto fuerte de los eventos. No indica ahorros reales ni garantiza que se repita el resultado en otro comedor.

## Datos propios

Usa un CSV UTF-8 separado por punto y coma con cabecera `fecha;reservas;evento;demanda`. Incluye al menos 15 días consecutivos en orden ascendente, fechas ISO, cantidades enteras no negativas y evento 0 o 1. Registra demanda total, incluyendo solicitudes sin atender. Si solo se observan ventas, los días en que se agotó la comida podrían ocultar demanda.

[DemandModel](src/main/java/dev/freddy/racion/DemandModel.java) suma la diferencia de reservas y penalizaciones por distinto evento (35), tipo de día (16) y día de la semana (4). Ordena por distancia, prioriza fechas recientes al empatar y estima la diferencia entre demanda y reservas de los siete vecinos.

Usa el cuantil q = costo de faltante / (1 + costo de faltante). Los cuantiles 15 y 85 describen los vecinos, sin garantía estadística de cobertura. Se avisa cuando el vecino más cercano está a más de 25 unidades o menos de tres comparten el indicador de evento. Las ponderaciones son heurísticas y deben contrastarse en cada contexto.

## Verificación

Usa JDK 27 y Maven 3.9 desde la carpeta del proyecto. `mvn verify` compila, empaqueta y ejecuta JUnit. Los datos de ejemplo son ficticios. El programa funciona localmente después de la compilación.
