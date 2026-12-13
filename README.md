# Impacto | 13 proyectos en Java 27

Explora tres proyectos de IA aplicada y diez herramientas de escritorio. Puedes editar un ejemplo, repetir el cálculo y copiar el resultado. Los proyectos funcionan sin conexión una vez compilados.

## IA aplicada

| Proyecto | Demostración |
| --- | --- |
| [Cita Local](ia/cita-local) | Recupera citas y detecta cifras o negaciones que merecen revisión. Incluye API local y evaluación de diez casos. |
| [Aula Bayes](ia/aula-bayes) | Tutor de SQL con historial H2, interfaz Swing y selección de ejercicios según el dominio estimado. |
| [Ración](ia/racion-forecast) | Pronostica demanda de un comedor y compara su error con repetir la semana anterior. |

Cada proyecto se puede compilar individualmente desde su propia carpeta. Consulta [la guía de IA](ia) para ejecutar las demostraciones.

## Abrir el panel de diez herramientas

Con Java 27 y Maven 3.9, desde la raíz del repositorio ejecuta lo siguiente.

```sh
mvn verify
java Panel.java
```

Selecciona una herramienta, pulsa **Ejecutar**, cambia los valores y vuelve a ejecutar. **Abrir archivo** admite entradas de texto UTF-8 de hasta 2 MB. Las ediciones son temporales y se pierden al cambiar de herramienta. **Ver guía** muestra el formato de cada archivo.

## Proyectos

| Herramienta | Problema que aborda |
| --- | --- |
| [Agua nocturna](agua-nocturna) | Detecta noches con consumo sostenido cuando una vivienda o local debería estar cerrado. |
| [Despensa FEFO](despensa-fefo) | Sugiere qué lotes de un mismo artículo entregar primero en un comedor comunitario para evitar que los más antiguos queden olvidados. |
| [Lectura de subtítulos](subtitulos) | Revisa archivos SRT de clases o tutoriales antes de publicarlos. |
| [Verifica tu respaldo](respaldo) | Encuentra documentos que faltan o cambiaron al copiar una carpeta, incluso cuando pesan lo mismo. |
| [Gastos compartidos](gastos-grupo) | Convierte aportes desiguales de un viaje en transferencias concretas. |
| [Horario compatible](horario-estudio) | Elige una sección por curso evitando cruces con el trabajo. |
| [Trueque de libros](trueque-libros) | Encuentra cadenas cerradas de intercambio entre estudiantes. |
| [Consumo por horario](energia) | Busca la franja de menor costo para un proceso que no se puede interrumpir y compara la elección con el horario actual. |
| [Fondo vecinal](fondo-vecinal) | Compara dos maneras de asignar un fondo común. |
| [Fusión sin conexión](fusion-offline) | Compara dos versiones de una ficha de campo con su original. |

## Una demostración en menos de un minuto

Prueba **Despensa FEFO**. Un comedor necesita repartir 35 unidades. En el orden de llegada quedarían 20 con fecha límite anterior a la próxima visita. La propuesta entrega esas 20 primero y toma otras 15 del siguiente lote. Cambia el pedido a 10 y observa cómo varía el riesgo.

[Consulta la investigación y las decisiones de diseño](INVESTIGACION.md). Los resultados de ejemplo son simulaciones reproducibles con datos ficticios.

## Validación y límites

- `mvn verify` compila los trece módulos y ejecuta sus pruebas JUnit. Cada directorio contiene su propio archivo de ejemplo, README, código y pruebas.
- `java Panel.java --verify` ejecuta los diez JAR con sus ejemplos sin abrir ventanas.
- `mvn -pl horario-estudio verify` ejecuta un módulo desde la raíz.
- `java -jar horario-estudio/target/horario-estudio.jar horario-estudio/ejemplo.txt` muestra el resultado en consola.
- El panel inicia cada JAR en un proceso independiente y espera hasta 90 segundos. Las entradas temporales se eliminan al terminar la ejecución normal. Usa la consola para operaciones largas o informes extensos.
- La plantilla opcional de integración continua se encuentra en [docs/tests.yml](docs/tests.yml).

## Otros proyectos del portafolio

- [Trazo ML](https://github.com/Freddy14gamer/trazo-ml) · Clasificación de gestos dibujados y aprendizaje incremental.
- [Faro Eval](https://github.com/Freddy14gamer/faro-eval) · Auditoría de ejemplos duplicados al medir un clasificador.

- [PrestaLab](https://github.com/Freddy14gamer/presta-lab) · Préstamo de kits con cliente Swing, API REST y PostgreSQL.
- [Kardex](https://github.com/Freddy14gamer/kardex-stock) · Inventario de almacén, reintentos y ventas concurrentes.
- [Turno](https://github.com/Freddy14gamer/turno-salas) · Reserva de salas con franjas exclusivas y comprobante de cancelación.
- [Cuadre](https://github.com/Freddy14gamer/cuadre-csv) · Conciliación de ventas y pagos con Java Swing.
- [Ruta mínima](https://github.com/Freddy14gamer/ruta-minima) · Repartos con vías cerradas y cálculo de desvíos.
- [Pulso](https://github.com/Freddy14gamer/pulso-logs) · Latencias y errores de servicios HTTP mediante histogramas.
- [Mesa](https://github.com/Freddy14gamer/mesa-flask) · Atención de incidencias con Flask y SQLite.
