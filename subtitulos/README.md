# Lectura de subtítulos

Revisa archivos SRT de clases o tutoriales antes de publicarlos. Señala bloques superpuestos, duraciones inválidas y texto que pasa demasiado rápido.

## Cómo usarlo

Desde la carpeta de este proyecto con Java 27 y Maven 3.9, ejecuta lo siguiente.

```sh
mvn verify
java -jar target/subtitulos.jar ejemplo.txt
```

También puedes abrir el [panel de escritorio](../README.md) y seleccionar **Lectura de subtítulos**.

## Datos de entrada y alcance

Acepta SubRip en UTF-8 con índices numéricos y horas HH:MM:SS,mmm. Usa como criterios editables 18 caracteres por segundo y 42 por línea. Cuenta espacios y etiquetas literales. Señala posibles problemas de lectura, sin evaluar el contenido del video.

## Cómo comprobar el resultado

Solo el bloque 2 presenta superposición y lectura rápida. Cambia su inicio a 00:00:04,000 y su fin a 00:00:06,500 para eliminar ambas alertas.

Consulta el [ejemplo](ejemplo.txt), la [implementación](src/main/java/dev/freddy/subtitulos/Subtitulos.java) y las [pruebas](src/test/java/dev/freddy/subtitulos/SubtitulosTest.java).
