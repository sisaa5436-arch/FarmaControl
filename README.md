# FarmaControl

Proyecto 4 de Programación Aplicada · Universidad Politécnica Salesiana.

**Líder del equipo:** Andrés Sisa.

FarmaControl es una aplicación de escritorio para la gestión de inventario, compras y ventas de una farmacia. Está desarrollada en Java con arquitectura MVC, interfaz Swing y almacenamiento local en archivos.

## Funcionalidades

- Acceso con roles de administrador y vendedor.
- Registro de productos, lotes, clientes y proveedores.
- Control de existencias, compras y ventas.
- Rotación de lotes por fecha de caducidad (FEFO).
- Alertas de stock mínimo y caducidad.
- Validación de datos y persistencia de operaciones.

## Estructura del código

| Paquete | Responsabilidad |
|---|---|
| `principal` | Inicio de la aplicación |
| `modelo` | Entidades y reglas del inventario |
| `vista` | Ventanas y formularios Swing |
| `controlador` | Coordinación de las operaciones y permisos |
| `datos` | Autenticación y persistencia local |

## Ejecución

Proyecto Eclipse compatible con JDK 17 o superior. Clase principal: `principal.Main`. En el primer inicio se configuran las claves de las cuentas locales.

## Documentación

- [Informe técnico (PDF)](calidad/FarmaControl_Informe_Tecnico.pdf) · [Versión Word](calidad/FarmaControl_Informe_Tecnico.docx)
- [Avances semanales](calidad/avances)
- [Plan de pruebas y matriz](calidad/FarmaControl_Plan_de_pruebas.pdf)
- [Pruebas automatizadas](calidad/Pruebas.java) · [Resultados registrados](calidad/resultado.txt)
- [Registro de actividades y revisiones del equipo](calidad/Seguimiento_equipo.md)
- [Información técnica complementaria](LEEME.md)

## Historial de desarrollo

La base del proyecto se desarrolló con asistencia de Codex y se importó a GitHub. Los aportes individuales y las revisiones del equipo se registran por separado.

- [Historial de commits](https://github.com/sisaa5436-arch/FarmaControl/commits/main/)
- [Respaldo del historial local original](FarmaControl.bundle)
