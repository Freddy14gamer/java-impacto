# Fusión sin conexión

Compara dos versiones de una ficha de campo con su original. Combina cambios independientes y detecta cuando dos ediciones aparentemente compatibles producen un intervalo de fechas imposible.

## Cómo usarlo

Desde la carpeta de este proyecto con Java 27 y Maven 3.9, ejecuta lo siguiente.

```sh
mvn verify
java -jar target/fusion-offline.jar ejemplo.txt
```

También puedes abrir el [panel de escritorio](../README.md) y seleccionar **Fusión sin conexión**.

## Datos de entrada y alcance

Una ficha por archivo. Cada fila contiene campo, valor original, versión local y versión remota separados por punto y coma. El valor vacío representa un campo vacío. Las fechas opcionales inicio y fin se escriben en ISO. Se conserva el original si hay conflicto y se etiqueta toda la propuesta para revisión. No escribe sobre las fuentes.

## Cómo comprobar el resultado

La zona queda en B. El estado necesita decisión humana y el cambio combinado de fechas dejaría el fin antes del inicio. Corrige ambos para obtener una propuesta compatible.

Consulta el [ejemplo](ejemplo.txt), la [implementación](src/main/java/dev/freddy/fusion/Fusion.java) y las [pruebas](src/test/java/dev/freddy/fusion/FusionTest.java).
