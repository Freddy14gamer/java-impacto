# Consumo por horario

Busca la franja de menor costo para un proceso que no se puede interrumpir y compara la elección con el horario actual. Se puede bloquear una hora de mantenimiento.

## Cómo usarlo

Desde la carpeta de este proyecto con Java 27 y Maven 3.9, ejecuta lo siguiente.

```sh
mvn verify
java -jar target/energia.jar ejemplo.txt
```

También puedes abrir el [panel de escritorio](../README.md) y seleccionar **Consumo por horario**.

## Datos de entrada y alcance

Primera fila con duración en horas, potencia constante en W y hora de inicio habitual. Luego, precios consecutivos por kWh desde las 00:00, hasta 24 valores separados por punto y coma. X indica hora bloqueada. Las tarifas son ilustrativas, sin impuestos ni cargos fijos. No se permiten ciclos que crucen medianoche.

## Cómo comprobar el resultado

Para dos horas a 1500 W, iniciar a las 03:00 cuesta 1.05. Se muestra la diferencia frente al inicio habitual y se evita la hora bloqueada.

Consulta el [ejemplo](ejemplo.txt), la [implementación](src/main/java/dev/freddy/energia/Energia.java) y las [pruebas](src/test/java/dev/freddy/energia/EnergiaTest.java).
