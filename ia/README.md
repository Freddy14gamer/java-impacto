# Laboratorio de IA local | Java 27

Tres aplicaciones independientes y dos proyectos complementarios para estudiar cómo aprende un programa, cómo recupera datos y cómo evaluar sus fallos. Los cinco funcionan en CPU con ejemplos locales.

| Proyecto | Qué puedes comprobar | Pruebas JUnit |
| --- | --- | ---: |
| [Cita Local](cita-local) | Una cifra inventada, una negación invertida y una paráfrasis que se pierde. | 8 |
| [Aula Bayes](aula-bayes) | Qué ejercicio se elige después de dos aciertos y un error de SQL. | 6 |
| [Ración](racion-forecast) | Si el pronóstico reduce el error de la referencia semanal en un conjunto simulado. | 6 |
| [Trazo ML](https://github.com/Freddy14gamer/trazo-ml) | Cómo cambia la clasificación de un gesto después de un ejemplo. | 5 |
| [Faro Eval](https://github.com/Freddy14gamer/faro-eval) | Cuánto cambia la métrica si apartas copias de los datos de entrenamiento. | 6 |

## Ejecutar los tres proyectos de esta carpeta

Desde la raíz de Java Impacto con Java 27 y Maven 3.9 ejecuta los siguientes comandos.

```sh
mvn -pl ia/cita-local,ia/aula-bayes,ia/racion-forecast verify
cd ia
java -jar cita-local/target/cita-local.jar cita-local/manual.tsv "préstamo de libros 14 días"
java -cp cita-local/target/cita-local.jar dev.freddy.cita.Bench cita-local/manual.tsv cita-local/evaluacion.tsv
java -jar aula-bayes/target/aula-bayes.jar --demo
java -jar racion-forecast/target/racion-forecast.jar racion-forecast/comedor.csv 62 1 2
```

Para practicar SQL en una ventana, entra en la carpeta de Aula Bayes y ejecuta el JAR sin argumentos. Trazo y Faro tienen sus propios repositorios y guías.

## Cómo interpretar los resultados

Las pruebas unitarias comprueban el comportamiento del código. Las demostraciones miden casos concretos elegidos para exponer tanto los aciertos como las limitaciones de los métodos. Los ejemplos pequeños o sintéticos no son evidencia de rendimiento en producción.
