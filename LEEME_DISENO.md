# FarmaControl - menú lateral

## Ejecutar en Eclipse

1. Extrae el ZIP.
2. En Eclipse, usa File > Import > General > Existing Projects into Workspace.
3. Selecciona la subcarpeta FarmaControl que contiene .project y src.
4. Abre src/principal/Main.java y usa Run As > Java Application.

Si ya tienes el proyecto abierto en Eclipse, puedes reemplazar los archivos indicados abajo dentro de tu copia actual y pulsar Refresh (F5).

## Cambios

- FarmaControl/src/vista/PanelFarmacia.java: menú izquierdo fijo, navegación del panel derecho, cabecera con degradado, tarjetas con totales reales, tablas y botones personalizados.
- FarmaControl/src/vista/Ventana.java: tamaño inicial de 1240 x 780 y mínimo de 1020 x 640. Se conserva el diseño del login y su autenticación.
- calidad/Pruebas.java: se adapta CP09 para comprobar el menú lateral, cada cambio de pantalla y las opciones de ambos roles. Se conservan los otros 14 casos.
- calidad/resultado.txt: salida real de las 15 pruebas aprobadas.

Administrador: Inventario, Lotes, Clientes, Proveedores, Compras, Ventas y Alertas.
Vendedor: Inventario, Lotes, Clientes, Ventas y Alertas.

No se modificaron controlador, modelo, almacenamiento ni las operaciones de los formularios. Los datos y las cuentas continúan en la ubicación que ya utiliza el programa.

## Verificación

Compilado para Java 17 y ejecutado con OpenJDK 25. Resultado: 15/15 casos aprobados, incluida la navegación por cada sección en los dos roles. Se revisó el renderizado del panel en 1240 x 740 y 1020 x 600, con inventario vacío y con datos de prueba.

Para repetir las pruebas, ejecuta en Git Bash desde la carpeta que contiene calidad y FarmaControl:

```bash
salida=$(mktemp -d)
javac --release 17 -encoding UTF-8 -d "$salida" $(find FarmaControl/src -name "*.java") calidad/Pruebas.java
java -Djava.awt.headless=true -cp "$salida" Pruebas
```

## Compartir los cambios

El archivo FarmaControl_Cambios_Diseno.zip contiene únicamente los archivos modificados y conserva sus rutas. Reemplázalos dentro de tu repositorio clonado y súbelos en una rama propia mediante Pull Request.

El ZIP completo contiene el proyecto actualizado y sus recursos; no contiene archivos compilados ni el antiguo archivo FarmaControl.bundle, que representaba otra versión del código.
