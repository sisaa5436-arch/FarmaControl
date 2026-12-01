# FarmaControl

Proyecto 4 de Programación Aplicada · Universidad Politécnica Salesiana. Aplicación de escritorio en Java para controlar productos, lotes, compras y ventas en una farmacia.

**Líder del equipo:** Andrés Sisa.

## Abrir en Eclipse

Clona este repositorio e importa la carpeta `FarmaControl` como proyecto existente. Usa JDK 17 o superior y ejecuta `ec.ups.farma.Main`. En el primer inicio define claves distintas para las cuentas admin y vendedor. Para probar la venta por caducidad, ingresa como admin y selecciona **Cargar ejemplo** con el inventario vacío.

## Seguimiento

- [Plan de pruebas y matriz](calidad/FarmaControl_Plan_de_pruebas.pdf)
- [Pruebas automatizadas](calidad/Pruebas.java) y [resultado de los 12 casos](calidad/resultado.txt)
- [Registro de actividades y revisiones del equipo](calidad/Seguimiento_equipo.md)
- Informe técnico de las cuatro fases: [PDF](calidad/FarmaControl_Informe_Tecnico.pdf) · [Word editable](calidad/FarmaControl_Informe_Tecnico.docx)
- [Tres avances semanales en PDF y Word](calidad/avances)

## Historial de la base

Los siete hitos de la base desarrollada con Codex se importaron con contenido idéntico a cada versión local. Los identificadores de GitHub cambiaron por la importación; el [respaldo Git](FarmaControl.bundle) conserva los commits locales originales. Estos hitos no sustituyen los aportes individuales ni las dos revisiones del grupo.

| Commit local | Commit en GitHub | Cambio |
|---|---|---|
| `d46fdc6` | [`d3df7a6`](https://github.com/sisaa5436-arch/FarmaControl/commit/d3df7a6c3d485fd347f3e6f15b5e754fcf5901eb) | Crear proyecto Eclipse, entidades y catálogo genérico |
| `1b0db3e` | [`3d7b635`](https://github.com/sisaa5436-arch/FarmaControl/commit/3d7b635301d29833e2ebee9af680bc9ba44b3758) | Guardar archivos por reemplazo atómico y autenticar las dos cuentas locales |
| `f127293` | [`fda9663`](https://github.com/sisaa5436-arch/FarmaControl/commit/fda96638a6200e0484741867ce65b786241d3ad4) | Implementar compras, alertas y ventas FEFO con permisos y persistencia |
| `dbaff37` | [`1094a7d`](https://github.com/sisaa5436-arch/FarmaControl/commit/1094a7d21ec8aaf9c81f2a3cf5032d60c1c25112) | Conectar login, inventario y mostrador de ventas con pantallas Swing |
| `02a297b` | [`a1ffdbc`](https://github.com/sisaa5436-arch/FarmaControl/commit/a1ffdbcfbf3a6008018434671439f7a518b240b8) | Añadir demostración reproducible con lotes de distintas caducidades |
| `95a4735` | [`ceb40ec`](https://github.com/sisaa5436-arch/FarmaControl/commit/ceb40ec85b29799c4d50eb82bd610d6224a678a9) | Verificar reglas con doce casos y preparar seguimiento del equipo |
| `4cb53f1` | [`3d017ed`](https://github.com/sisaa5436-arch/FarmaControl/commit/3d017edc1ee64b63e7d6b0690f60cae7113457a7) | Documentar alcance del parcial, matriz de trazabilidad y criterios de aceptación |
