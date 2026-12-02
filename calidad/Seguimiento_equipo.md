# FarmaControl · Registro de actividades y revisiones

Registro de seguimiento del Proyecto 4 de Programación Aplicada.

**Equipo según los informes:** Andrés Sisa, Matías Martínez, Luis Zumba y Carolina Cevallos. Los autores de los commits se muestran con sus cuentas de GitHub; la correspondencia de LissetteCevallos y NandorPz con los nombres de los informes queda por confirmar.

Las actividades de la siguiente tabla corresponden a la planificación del equipo. Los campos vacíos representan información pendiente de registrar, no actividades realizadas. Los commits de la base asistida están identificados como Codex; las contribuciones individuales se documentan mediante sus propios commits y Pull Requests.

## Aportes individuales integrados

| Integrante | Aporte | Commit original | Pull Request | Estado |
|---|---|---|---|---|
| Matías Martínez (Msopla) | Diseño de acceso, recursos gráficos y componentes Swing | [dbcd2e4](https://github.com/sisaa5436-arch/FarmaControl/commit/dbcd2e42b1fd50bd2bf341aa4a419b01bd02ad40) | [#1](https://github.com/sisaa5436-arch/FarmaControl/pull/1) | Integrado |
| LissetteCevallos | Espaciado de formularios y mensajes de validación | [a1652bb](https://github.com/sisaa5436-arch/FarmaControl/commit/a1652bb492e146fad7708f441a4558b38e47bb71) | [#2](https://github.com/sisaa5436-arch/FarmaControl/pull/2) | Integrado |
| NandorPz | CP13–CP15: nombres vacíos, precios con más de dos decimales y cantidades negativas | [e182807](https://github.com/sisaa5436-arch/FarmaControl/commit/e182807bb4443f8e59e3672898557099bc178417) | [#3](https://github.com/sisaa5436-arch/FarmaControl/pull/3) | Integrado |

Los tres aportes se incorporaron a `main` conservando los commits originales. La revisión técnica e integración se realizaron con asistencia de IA, según los registros de los Pull Requests y commits de integración. El [resultado registrado](resultado.txt) contiene 15/15 casos aprobados; el plan de pruebas PDF documenta los 12 casos iniciales. La revisión formal entre integrantes y los acuerdos del equipo requieren sus propias evidencias.

## Planificación de actividades

Fechas acordadas transcritas de las tablas de seguimiento de los tres avances. Una asignación no acredita por sí sola su ejecución.

| Semana / fecha acordada | Responsable | Actividad | Estado o evidencia |
|---|---|---|---|
| 1 · 15/11/2026 | Andrés Sisa | Acordar alcance y fechas | Planificación documentada; confirmación pendiente |
| 1 · 15/11/2026 | Luis Zumba | Revisar catálogo genérico | Asignación documentada |
| 1 · 15/11/2026 | Matías Martínez | Verificar login y permisos | Asignación documentada; aporte posterior en PR #1 |
| 1 · 15/11/2026 | Carolina Cevallos | Importar y abrir en Eclipse | Asignación documentada; ejecución individual no acreditada |
| 2 · 22/11/2026 | Andrés Sisa | Contrastar roles y alcance | Asignación documentada |
| 2 · 22/11/2026 | Luis Zumba | Revisar saldos de lotes | Asignación documentada |
| 2 · 22/11/2026 | Matías Martínez | Revisar compra y proveedor | Asignación documentada |
| 2 · 22/11/2026 | Carolina Cevallos | Demostrar venta FEFO | Asignación documentada; CP04 verifica el sistema |
| 3 · 29/11/2026 | Andrés Sisa | Coordinar dos revisiones | Integración posterior de PR #1–#3; revisiones formales entre estudiantes pendientes de acreditar |
| 3 · 29/11/2026 | Luis Zumba | Repetir casos de inventario | Asignación documentada |
| 3 · 29/11/2026 | Matías Martínez | Probar la interfaz en Eclipse | PR #1 integrado; ejecución individual en Eclipse no acreditada |
| 3 · 29/11/2026 | Carolina Cevallos | Vincular pruebas y aportes | Asignación documentada |

## Acuerdos y seguimiento

| Fecha (Ecuador) | Actividad o acuerdo | Evidencia |
|---|---|---|
| 15/11/2026 | Distribución prevista de acceso y estructura | Avance 1, página 2 |
| 22/11/2026 | Distribución prevista de inventario y flujo de venta | Avance 2, página 2 |
| 29/11/2026 | Distribución prevista de validación y cierre | Avance 3, página 2 |
| 01/12/2026 | Integración de interfaz, formularios y pruebas adicionales | PR #1, #2 y #3; historial de GitHub |

## Revisiones de código

| Revisión técnica | Alcance | Evidencia | Estado |
|---|---|---|---|
| Interfaz | Cambios en pantalla de acceso y recursos gráficos | [PR #1](https://github.com/sisaa5436-arch/FarmaControl/pull/1) | Integrado el 01/12/2026 |
| Formularios | Espaciado y mensajes de validación | [PR #2](https://github.com/sisaa5436-arch/FarmaControl/pull/2) | Integrado el 01/12/2026 |
| Pruebas | CP13–CP15 y conservación de datos ante entradas inválidas | [PR #3](https://github.com/sisaa5436-arch/FarmaControl/pull/3) | Integrado el 01/12/2026 |

La revisión técnica e integración fueron asistidas por IA. Los PR integrados no sustituyen las dos revisiones formales entre integrantes previstas en el proyecto. No se dispone de actas o aprobaciones individuales que las acrediten. Las fechas de GitHub se expresan en hora de Ecuador (UTC−5).

## Convenciones técnicas

- Java 17 y codificación UTF-8.
- Paquetes en minúsculas, clases en PascalCase, métodos y variables en camelCase, constantes en mayúsculas.
- Arquitectura MVC: vista para entradas y presentación, controlador para sesión y coordinación de escritura, modelo para reglas de negocio.
- Importes con `BigDecimal` y fechas con `LocalDate`.

La contrastación con la guía oficial de codificación permanece pendiente de registro.
