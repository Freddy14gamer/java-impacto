# Gastos compartidos

Convierte aportes desiguales de un viaje en transferencias concretas. Reparte cada céntimo de una cuenta común y deja visible quién asume el redondeo.

## Cómo usarlo

Desde la carpeta de este proyecto con Java 27 y Maven 3.9, ejecuta lo siguiente.

```sh
mvn verify
java -jar target/gastos-grupo.jar ejemplo.txt
```

También puedes abrir el [panel de escritorio](../README.md) y seleccionar **Gastos compartidos**.

## Datos de entrada y alcance

Una línea por participante con nombre único y total pagado, separados por punto y coma. Se asume una sola moneda y reparto igualitario. Los céntimos sobrantes se asignan por orden alfabético. Se emparejan saldos deudores y acreedores hasta agotarlos, sin garantizar el mínimo global de transferencias.

## Cómo comprobar el resultado

Beto y Carla pagan 33.33 cada uno a Ana. La parte de Ana es 33.34. Las tres partes suman exactamente 100.00.

Consulta el [ejemplo](ejemplo.txt), la [implementación](src/main/java/dev/freddy/gastos/Gastos.java) y las [pruebas](src/test/java/dev/freddy/gastos/GastosTest.java).
