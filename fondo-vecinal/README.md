# Fondo vecinal

Compara dos maneras de asignar un fondo común. Calcula la combinación con mayor puntuación y cuánto cambia al exigir representación de todas las zonas presentes.

## Cómo usarlo

Desde la carpeta de este proyecto con Java 27 y Maven 3.9, ejecuta lo siguiente.

```sh
mvn verify
java -jar target/fondo-vecinal.jar ejemplo.txt
```

También puedes abrir el [panel de escritorio](../README.md) y seleccionar **Fondo vecinal**.

## Datos de entrada y alcance

Primera línea con presupuesto en unidades enteras. Por propuesta, indica nombre único, zona, costo positivo y puntos no negativos separados por punto y coma. Enumeración exacta de hasta 20 propuestas, con desempate por menor gasto y luego orden de exploración. Los puntos son aditivos y no representan personas únicas. Es una simulación educativa, sin validez como mecanismo oficial de votación.

## Cómo comprobar el resultado

Se pasa de 145 a 140 puntos al incluir ambas zonas. Quedan visibles los proyectos elegidos y el costo de exigir cobertura. Prueba a reducir el presupuesto a 60.

Consulta el [ejemplo](ejemplo.txt), la [implementación](src/main/java/dev/freddy/fondo/Fondo.java) y las [pruebas](src/test/java/dev/freddy/fondo/FondoTest.java).
