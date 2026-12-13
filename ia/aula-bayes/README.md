# Aula Bayes | Tutor adaptativo de SQL

Practica filtros, agrupaciones y uniones en una ventana de escritorio. El tutor selecciona el siguiente tema según tus respuestas, explica cada ejercicio y permite retirar un intento accidental sin perder el resto del progreso.

**Java 27 · Swing · Seguimiento bayesiano del aprendizaje · H2 · JDBC · DAO**

## Abrir el tutor

```sh
mvn verify
java -jar target/aula-bayes.jar
```

El [banco de preguntas](src/main/resources/questions.tsv) incluye nueve ejercicios, tres por tema. Cada fila contiene tema, pregunta, tres alternativas, índice correcto desde cero y explicación. Si cambias el archivo vuelve a compilar. El historial de una persona queda en `data/` en la carpeta de ejecución. Las respuestas permanecen en ese equipo.

## Reproducir la decisión

```sh
java -jar target/aula-bayes.jar --demo
```

Este modo usa una base H2 en memoria. Tras dos aciertos y un error en temas distintos se obtiene el siguiente estado.

| Tema | Respuesta | Estimación de dominio |
| --- | --- | ---: |
| Filtros | Correcta | 55.3 % |
| Agrupaciones | Incorrecta | 19.0 % |
| Uniones | Correcta | 55.3 % |

Se recomienda otra pregunta de agrupaciones. La aplicación visita cada tema una vez antes de priorizar el de menor estimación. Limita a dos los intentos consecutivos en un tema cuando hay otras opciones.

## Modelo y datos

El enfoque se basa en [Bayesian Knowledge Tracing](https://www.mdpi.com/2624-8611/5/3/50). [Mastery](src/main/java/dev/freddy/aula/Mastery.java) usa un dominio inicial de 0.25, probabilidad de adivinar de un tercio, probabilidad de error pese al dominio de 0.10 y aprendizaje por intento de 0.15. Son supuestos para la demostración. No se han calibrado con estudiantes.

Cada respuesta actualiza la creencia mediante Bayes y aplica una transición de aprendizaje. [PracticeDao](src/main/java/dev/freddy/aula/PracticeDao.java) guarda el tema, acierto y hora con consultas parametrizadas. Al deshacer se elimina el último evento y se reconstruyen las probabilidades.

La demostración calcula un Brier de 0.2590 en tres respuestas. El valor es la media de los errores cuadrados entre la probabilidad predicha **antes** de cada pregunta y el resultado binario. Un valor menor indica menor error. La muestra es ilustrativa. No uses estas probabilidades como calificaciones o para decisiones académicas.

## Verificación

Usa JDK 27 y Maven 3.9 desde la carpeta del proyecto. `mvn verify` compila, empaqueta y ejecuta JUnit. Los datos de ejemplo son ficticios. El programa funciona localmente después de la compilación.
