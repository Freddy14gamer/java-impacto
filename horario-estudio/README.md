# Horario compatible

Elige una sección por curso evitando cruces con el trabajo. Si el horario es imposible, identifica un conjunto mínimo por inclusión de compromisos incompatibles para negociar un cambio.

## Cómo usarlo

Desde la carpeta de este proyecto con Java 27 y Maven 3.9, ejecuta lo siguiente.

```sh
mvn verify
java -jar target/horario-estudio.jar ejemplo.txt
```

También puedes abrir el [panel de escritorio](../README.md) y seleccionar **Horario compatible**.

## Datos de entrada y alcance

Una fila por opción con cuatro campos separados por punto y coma. Indica curso, día abreviado de lunes a domingo (LU, MA, MI, JU, VI, SA, DO), inicio y fin HH:mm. Los bloques obligatorios llevan nombre único. Cada opción ocupa una sesión semanal. Búsqueda exhaustiva para horarios pequeños, hasta 20 grupos. Se aceptan clases contiguas.

## Cómo comprobar el resultado

Se elige Programación el martes y Redes el lunes. Quita la última línea para obtener una explicación de por qué ya no hay solución.

Consulta el [ejemplo](ejemplo.txt), la [implementación](src/main/java/dev/freddy/horario/Horario.java) y las [pruebas](src/test/java/dev/freddy/horario/HorarioTest.java).
