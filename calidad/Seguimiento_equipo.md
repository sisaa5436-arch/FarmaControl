# FarmaControl · Registro del equipo

Esta es una propuesta de organización. El equipo acuerda nombres y fechas; las filas vacías no son evidencia de trabajo cumplido. Los commits de la base asistida están identificados como Codex. Cada estudiante usa su propia cuenta para sus cambios y conserva el vínculo al commit o PR.

| Tarea propuesta | Responsable | Fecha acordada | Avance | Evidencia verificable |
|---|---|---|---|---|
| Contrastar el alcance del parcial con el docente y asignar las tareas | | | | |
| Revisar login, cierre de sesión y permisos de los dos roles | | | | |
| Validar productos, lotes, compras, proveedores y clientes | | | | |
| Demostrar venta FEFO, bloqueo de vencidos y alertas | | | | |
| Probar en Eclipse, reproducir los casos y registrar incidencias | | | | |
| Integrar cambios y preparar la sustentación de cada aporte | | | | |

## Acuerdos y seguimiento
| Fecha | Participantes | Acuerdo o dificultad | Responsable y plazo | Evidencia o estado |
|---|---|---|---|---|
| | | | | |

## Revisiones de código
| Revisión | Alcance propuesto | PR y revisor | Observación real | Corrección y verificación | Estado |
|---|---|---|---|---|---|
| 1 | Permisos en controlador, campos obligatorios, flujo de navegación | | | | Pendiente |
| 2 | Rotación FEFO, persistencia de ventas, límites de alertas | | | | Pendiente |

Antes de cerrar cada revisión se debe vincular el comentario, el commit que lo atiende y la prueba repetida. Si no hubo cambios solicitados, registrar la aprobación real. El líder coordina los plazos y comunica retrasos; cada integrante prueba y explica sus propios cambios.

## Convenciones aplicadas a la base
Java 17, UTF-8, paquetes en minúsculas, clases en PascalCase, métodos y variables en camelCase, constantes en MAYÚSCULAS. La vista recoge las entradas; el controlador verifica la sesión y confirma la escritura; el modelo decide las reglas. Los importes usan BigDecimal y las fechas LocalDate. Al recibir la guía oficial de codificación, el equipo debe contrastar estas convenciones y registrar los ajustes.
