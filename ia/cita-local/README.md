# Cita Local | Evidencia para revisar respuestas de IA

Una respuesta afirma que la biblioteca presta libros por 14 días. ¿En qué documento aparece ese plazo? El programa recupera fragmentos literales con su identificador y marca las cifras y negaciones que conviene revisar. Permite trabajar con texto propio sin subirlo a un servicio externo.

**Java 27 · Recuperación de información · BM25 · API HTTP local · Hilos virtuales**

## Probar con una afirmación

```sh
mvn verify
java -jar target/cita-local.jar manual.tsv "La biblioteca permite el préstamo de libros durante 14 días"
```

El resultado incluye una cita con el plazo registrado y una alerta sobre la cifra consultada.

```text
[BIB-01] La biblioteca permite el préstamo de libros durante 7 días.
BM25 5.742 | REVISAR
Cifras sin respaldo: [14]
```

[manual.tsv](manual.tsv) contiene un fragmento por línea en UTF-8. Cada línea tiene un identificador único y el fragmento separados por una tabulación, sin cabecera. Escoge identificadores que permitan volver al documento original.

## Integrar en un flujo de revisión

```sh
java -jar target/cita-local.jar manual.tsv --server
```

Desde otra terminal envía una sola afirmación de hasta 8192 bytes por solicitud.

```sh
curl -H 'Content-Type: text/plain; charset=utf-8' --data-binary 'El laboratorio acepta reservas los domingos' http://127.0.0.1:8094/evidence
```

Esta consulta marca el cambio de negación. El servidor escucha únicamente en la interfaz local, sin autenticación. Evita cargar información confidencial en equipos compartidos. Pulsa Control+C para detenerlo.

## Medición y fallo conocido

```sh
java -cp target/cita-local.jar dev.freddy.cita.Bench manual.tsv evaluacion.tsv
```

En [diez casos de prueba](evaluacion.tsv) el primer fragmento o la abstención coincide con lo esperado en 9 de 10. También acierta 9 de 10 decisiones de revisión. Se abstiene tres veces, dos de ellas justificadas. La frase sobre una sala experimental que facilita aparatos durante tres horas usa palabras distintas a las del fragmento LAB-01. El buscador pierde esa coincidencia. Estos casos son pequeños y diseñados junto con el programa.

## Cómo funciona

[Index](src/main/java/dev/freddy/cita/Index.java) puntúa por BM25 con k1 de 1.2 y b de 0.75, parámetros documentados en [Apache Lucene](https://lucene.apache.org/core/10_5_2/core/org/apache/lucene/search/similarities/BM25Similarity.html). El algoritmo se implementó en Java sin servicios de terceros.

Se exige al menos la mitad de los términos significativos. Primero se recuperan hasta tres citas, luego se comparan cifras y presencia de negaciones. La puntuación mide relevancia léxica. Una coincidencia de tokens no prueba que el documento confirme la afirmación. Las unidades, los sinónimos y el alcance de una negación requieren revisión humana.

## Verificación

Usa JDK 27 y Maven 3.9 desde la carpeta del proyecto. `mvn verify` compila, empaqueta y ejecuta JUnit. Los datos de ejemplo son ficticios. El programa funciona localmente después de la compilación.
