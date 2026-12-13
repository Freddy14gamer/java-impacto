# Agua nocturna

Detecta noches con consumo sostenido cuando una vivienda o local debería estar cerrado. Ayuda a decidir qué lecturas revisar antes de llamar a mantenimiento.

## Cómo usarlo

Desde la carpeta de este proyecto con Java 27 y Maven 3.9, ejecuta lo siguiente.

```sh
mvn verify
java -jar target/agua-nocturna.jar ejemplo.txt
```

También puedes abrir el [panel de escritorio](../README.md) y seleccionar **Agua nocturna**.

## Datos de entrada y alcance

Primera línea con el umbral positivo en litros por hora. Después, lecturas acumuladas en litros enteros con fecha y hora local ISO separadas por punto y coma. Se necesitan las cinco lecturas de 01:00 a 05:00 en orden cronológico por noche. Un reinicio del medidor invalida esa noche. Una alerta no confirma una fuga.

## Cómo comprobar el resultado

La primera madrugada registra 19 litros y supera el mínimo en los cuatro intervalos. La segunda carece de datos suficientes.

Consulta el [ejemplo](ejemplo.txt), la [implementación](src/main/java/dev/freddy/agua/Agua.java) y las [pruebas](src/test/java/dev/freddy/agua/AguaTest.java).
