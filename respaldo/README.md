# Verifica tu respaldo

Encuentra documentos que faltan o cambiaron al copiar una carpeta, incluso cuando pesan lo mismo. El reporte distingue archivos extra y omite enlaces simbólicos.

## Cómo usarlo

Desde la carpeta de este proyecto con Java 27 y Maven 3.9, ejecuta lo siguiente.

```sh
mvn verify
java -jar target/respaldo.jar ejemplo.txt
```

También puedes abrir el [panel de escritorio](../README.md) y seleccionar **Verifica tu respaldo**.

## Datos de entrada y alcance

Dos líneas con las carpetas de origen y copia. Se admiten rutas absolutas o relativas al archivo de configuración. La lectura usa SHA-256 en bloques y solo compara archivos regulares, sin modificar ni borrar nada. Trabaja con carpetas que no cambien durante la lectura. No compara permisos ni fechas.

## Cómo comprobar el resultado

Las dos carpetas tienen una guía idéntica, un archivo distinto del mismo tamaño, un archivo ausente y otro extra. Solo muestra los tres últimos.

Consulta el [ejemplo](ejemplo.txt), la [implementación](src/main/java/dev/freddy/respaldo/Respaldo.java) y las [pruebas](src/test/java/dev/freddy/respaldo/RespaldoTest.java).
