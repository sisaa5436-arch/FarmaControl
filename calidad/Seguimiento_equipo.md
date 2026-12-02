# FarmaControl · Registro de actividades y revisiones

Registro de seguimiento del Proyecto 4 de Programación Aplicada.

Las actividades de la siguiente tabla corresponden a la planificación del equipo. Los campos vacíos representan información pendiente de registrar, no actividades realizadas. Los commits de la base asistida están identificados como Codex; las contribuciones individuales se documentan mediante sus propios commits y Pull Requests.

## Aportes individuales integrados

| Integrante | Aporte | Commit original | Pull Request | Estado |
|---|---|---|---|---|
| Matías Martínez (Msopla) | Diseño de acceso, recursos gráficos y componentes Swing | [dbcd2e4](https://github.com/sisaa5436-arch/FarmaControl/commit/dbcd2e42b1fd50bd2bf341aa4a419b01bd02ad40) | [#1](https://github.com/sisaa5436-arch/FarmaControl/pull/1) | Integrado |
| Lissette Cevallos | Espaciado de formularios y mensajes de validación | [a1652bb](https://github.com/sisaa5436-arch/FarmaControl/commit/a1652bb492e146fad7708f441a4558b38e47bb71) | [#2](https://github.com/sisaa5436-arch/FarmaControl/pull/2) | Integrado |
| NandorPz | CP13–CP15: nombres vacíos, precios con más de dos decimales y cantidades negativas | [e182807](https://github.com/sisaa5436-arch/FarmaControl/commit/e182807bb4443f8e59e3672898557099bc178417) | [#3](https://github.com/sisaa5436-arch/FarmaControl/pull/3) | Integrado |

Los tres aportes se incorporaron a `main` conservando los commits originales. La revisión técnica e integración se realizaron con asistencia de IA, según los registros de los Pull Requests y commits de integración. El [resultado registrado](resultado.txt) contiene 15/15 casos aprobados; el plan de pruebas PDF documenta los 12 casos iniciales. La revisión formal entre integrantes y los acuerdos del equipo requieren sus propias evidencias.

## Planificación de actividades

| Actividad | Responsable | Fecha acordada | Avance | Evidencia |
|---|---|---|---|---|
| Contrastar el alcance del parcial con el docente y asignar las tareas | | | | |
| Revisar inicio y cierre de sesión y permisos de ambos roles | | | | |
| Validar productos, lotes, compras, proveedores y clientes | | | | |
| Verificar venta FEFO, bloqueo de vencidos y alertas | | | | |
| Ejecutar pruebas en Eclipse y registrar incidencias | | | | |
| Integrar cambios y preparar la sustentación de los aportes | | | | |

## Acuerdos del equipo

| Fecha | Participantes | Acuerdo o dificultad | Responsable y plazo | Evidencia o estado |
|---|---|---|---|---|
| | | | | |

## Revisiones de código

| Revisión | Alcance | PR y revisor | Observación | Corrección y verificación | Estado |
|---|---|---|---|---|---|
| 1 | Permisos en controlador, campos obligatorios y navegación | | | | Pendiente |
| 2 | Rotación FEFO, persistencia de ventas y límites de alertas | | | | Pendiente |

Evidencia de revisión: comentarios, aprobación o correcciones vinculadas al Pull Request, commits correspondientes y resultado de las pruebas repetidas, según corresponda.

## Convenciones técnicas

- Java 17 y codificación UTF-8.
- Paquetes en minúsculas, clases en PascalCase, métodos y variables en camelCase, constantes en mayúsculas.
- Arquitectura MVC: vista para entradas y presentación, controlador para sesión y coordinación de escritura, modelo para reglas de negocio.
- Importes con `BigDecimal` y fechas con `LocalDate`.

La contrastación con la guía oficial de codificación permanece pendiente de registro.
