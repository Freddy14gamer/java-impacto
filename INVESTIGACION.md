# De la necesidad al caso de prueba

El objetivo de esta revisión fue identificar qué decisiones todavía debe tomar una persona cuando usa una herramienta. Las referencias sirven de punto de partida para implementaciones propias. Las comparaciones describen ejemplos reproducibles y no acreditan exclusividad, ahorro medido ni adopción por las entidades mencionadas.

## 1. ¿Cuánto producto sigue en riesgo después del reparto?

La [FAO en Perú](https://www.fao.org/peru/noticias/detail/fao-y-midagri-fortalecen-acciones-para-reducir-la-p%C3%A9rdida-y-desperdicio-de-alimentos-en-el-per%C3%BA/es) describe iniciativas para reducir pérdidas en la cadena de alimentos. [Odoo](https://www.odoo.com/documentation/master/applications/inventory_and_mrp/inventory/shipping_receiving/removal_strategies/fefo.html) documenta la estrategia FEFO.

[Despensa](despensa-fefo) compara dos escenarios para una misma demanda y un mismo horizonte de visita. Considera el archivo en orden de llegada y repite el cálculo priorizando la fecha límite. En el ejemplo, el riesgo residual baja de 20 a 0 unidades. La comparación supone que no hay otras salidas entre visitas. Para validarla en un comedor habría que contrastar esos saldos con registros reales de descarte.

## 2. ¿Qué pasa si dos ediciones válidas forman una ficha inválida?

[ODK Central](https://docs.getodk.org/central-api-entity-management/) distingue colisiones sobre una misma propiedad y cambios independientes. [CouchDB](https://docs.couchdb.org/en/stable/replication/conflicts.html) explica la resolución de revisiones concurrentes.

[Fusión](fusion-offline) examina tres versiones por campo y después valida la relación entre fechas. Al retrasar el inicio en una copia y adelantar el fin en otra, cada edición aislada es válida en el ejemplo. Su combinación deja el fin antes del inicio. El informe bloquea la recomendación automática y presenta los valores para revisión. La herramienta trabaja con una ficha por ejecución y no implementa replicación de bases de datos.

## 3. ¿Qué restricciones explican que un horario resulte imposible?

[UniTime](https://help.unitime.org/student-scheduling-assistant) considera cursos alternativos y franjas libres. [Horario compatible](horario-estudio) permite representar trabajo y estudios en el mismo archivo. Si no hay solución, intenta retirar cada grupo de opciones hasta que retirar cualquiera de los restantes sí permita una solución. El conjunto obtenido es mínimo por inclusión y puede haber más de uno. Una prueba verifica que un curso sin cruces queda fuera de la explicación.

## 4. ¿Cómo cambia una selección al incluir todas las zonas?

El [MEF de Perú](https://www.mef.gob.pe/es/presupuesto-participativo) explica la participación en la asignación de recursos. El [método de cuotas iguales](https://equalshares.net/) propone representar preferencias individuales distribuyendo presupuesto por votante.

[Fondo vecinal](fondo-vecinal) realiza otro experimento. Con datos agregados, enumera las combinaciones factibles y compara el máximo de puntos con el máximo que cubre cada zona. La diferencia del ejemplo es de cinco puntos. Si la cobertura es imposible, lo indica. El modelo carece de votos individuales y no implementa cuotas iguales ni sustituye reglas oficiales.

## 5. ¿Hay datos suficientes para marcar consumo fuera de horario?

[WaterSense de la EPA](https://www.epa.gov/watersense/home-maintenance) propone comprobar el medidor en periodos sin consumo previsto. [Agua nocturna](agua-nocturna) distingue una noche con consumo continuo de otra con datos incompletos o con retroceso del medidor. El umbral lo elige el usuario. Para evaluar falsos positivos haría falta registrar consumos programados, como el llenado de un tanque.

## 6. ¿Se alcanza a leer un subtítulo?

[Subtitle Edit](https://subtitleedit.github.io/subtitleedit/features/list-errors.html) documenta comprobaciones de tiempos y velocidad. [W3C](https://www.w3.org/WAI/WCAG22/Understanding/captions-prerecorded.html) explica que el acceso al contenido también depende de identificar voces y sonidos relevantes.

[Lectura de subtítulos](subtitulos) ofrece una revisión local del texto SRT con marcas por índice. La superposición y la velocidad se miden por separado. Los umbrales son parámetros del ejemplo. Revisar la sincronización con el hablante y la información sonora sigue requiriendo revisar el material original.
