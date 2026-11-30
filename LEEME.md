# FarmaControl · Proyecto 4 de Programación Aplicada

**Proyecto Eclipse:** descomprime el ZIP. En Eclipse abre File → Import → General → Existing Projects into Workspace. Selecciona la carpeta FarmaControl y pulsa Finish. Configura un JDK 17 o posterior. Abre src → ec.ups.farma → Main.java y selecciona Run As → Java Application.

**Primer inicio:** crea dos claves diferentes de al menos ocho caracteres. Las cuentas se llaman admin y vendedor. Accede como admin. Para usar la demo, pulsa Cargar ejemplo con la farmacia vacía. Para empezar con datos propios, registra productos, clientes y, según el caso, lotes iniciales o compras a proveedores.

**Demostración:** con los datos de ejemplo, abre Ventas → Nueva venta. Escoge C01, G01 y 5 unidades. El comprobante V-1 indica 2 unidades de CERCANO y 3 de TARDIO, total USD 12,50. En Inventario quedan 2 unidades disponibles; las 4 vencidas siguen en Lotes. Cierra sesión e ingresa como vendedor para comprobar las restricciones.

**Datos:** carpeta FarmaControl/datos-locales dentro de la carpeta personal del usuario. Solo una instancia por carpeta. Cierra la aplicación antes de respaldar los archivos. Los datos de muestra son ficticios y se guardan como las demás operaciones. Esta versión académica usa un producto por venta, permite repartirlo entre lotes y no emite facturas fiscales. La confirmación de receta registra la revisión del operador, no verifica un documento clínico.

**Git:** repositorio del equipo: https://github.com/sisaa5436-arch/FarmaControl. Para trabajar con los demás integrantes, clona este repositorio. El archivo FarmaControl.bundle conserva el historial local anterior a la publicación. El README relaciona sus identificadores con los de GitHub.

**Pruebas:** calidad/Pruebas.java no es necesario para ejecutar la aplicación. Para repetir las pruebas en Windows, Linux o macOS con JDK 17+, desde la carpeta que contiene FarmaControl y calidad crea una carpeta vacía build y ejecuta:
    javac -encoding UTF-8 -d build -sourcepath FarmaControl/src calidad/Pruebas.java
    java -Djava.awt.headless=true -cp build Pruebas
Los casos usan un directorio temporal. El plan, la matriz y los resultados se entregan aparte del proyecto Eclipse.
