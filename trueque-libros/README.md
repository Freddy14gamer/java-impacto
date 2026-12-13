# Trueque de libros

Encuentra cadenas cerradas de intercambio entre estudiantes. Permite conseguir el libro buscado incluso si nadie acepta un intercambio directo.

## Cómo usarlo

Desde la carpeta de este proyecto con Java 27 y Maven 3.9, ejecuta lo siguiente.

```sh
mvn verify
java -jar target/trueque-libros.jar ejemplo.txt
```

También puedes abrir el [panel de escritorio](../README.md) y seleccionar **Trueque de libros**.

## Datos de entrada y alcance

Cada fila contiene identificador de participante, ejemplar ofrecido y ejemplar deseado separados por punto y coma. Usa un código único por ejemplar. Cada participante ofrece y solicita un único ejemplar. Se muestran solo ciclos completos. Las cadenas abiertas quedan fuera.

## Cómo comprobar el resultado

Ana entrega MAT a Inés, Inés entrega SQL a Luis y Luis entrega FIS a Ana. Raúl queda pendiente porque nadie ofrece ING.

Consulta el [ejemplo](ejemplo.txt), la [implementación](src/main/java/dev/freddy/trueque/Trueque.java) y las [pruebas](src/test/java/dev/freddy/trueque/TruequeTest.java).
