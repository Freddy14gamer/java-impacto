# Despensa FEFO

Sugiere qué lotes de un mismo artículo entregar primero en un comedor comunitario para evitar que los más antiguos queden olvidados.

## Cómo usarlo

Desde la carpeta de este proyecto con Java 27 y Maven 3.9, ejecuta lo siguiente.

```sh
mvn verify
java -jar target/despensa-fefo.jar ejemplo.txt
```

También puedes abrir el [panel de escritorio](../README.md) y seleccionar **Despensa FEFO**.

## Datos de entrada y alcance

Primera fila con fecha de reparto y cantidad solicitada. Después, un lote por línea con identificador único, fecha límite y unidades positivas. Usa punto y coma. La fecha límite se considera inclusiva. El informe solo compara fechas y cantidades. La aptitud del producto requiere revisión por separado.

## Cómo comprobar el resultado

El lote C queda excluido. Se reservan 20 del B y 15 del A. Si aumentas el pedido a 90, faltan 10 unidades.

Consulta el [ejemplo](ejemplo.txt), la [implementación](src/main/java/dev/freddy/despensa/Despensa.java) y las [pruebas](src/test/java/dev/freddy/despensa/DespensaTest.java).

## Riesgo antes de la próxima visita

Ordena los lotes por llegada para comparar ese orden con FEFO. Puedes indicar la próxima visita en el tercer campo de la primera fila, por ejemplo `2026-08-12;35;2026-08-19`. Si se omite, se usan siete días. Se cuentan las unidades que quedarían con fecha límite anterior a la visita en cada escenario. El ejemplo arroja 20 por llegada y 0 por FEFO.
