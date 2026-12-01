# FarmaControl · Información técnica

Proyecto 4 de Programación Aplicada · Universidad Politécnica Salesiana.

## Requisitos y ejecución

- Java JDK 17 o superior.
- Proyecto Eclipse: carpeta `FarmaControl`.
- Clase principal: `ec.ups.farma.Main`.

El proyecto se importa en Eclipse como proyecto existente. En el primer inicio se configuran dos claves diferentes de al menos ocho caracteres para las cuentas `admin` y `vendedor`.

## Datos y alcance

Los datos se almacenan en `FarmaControl/datos-locales`, dentro de la carpeta personal del usuario. Se admite una instancia por carpeta. La aplicación debe estar cerrada antes de respaldar los archivos.

Esta versión académica registra un producto por venta, permite distribuir las unidades entre varios lotes y no emite facturas fiscales. La confirmación de receta registra la revisión del operador, sin verificar documentos clínicos.

## Datos de demostración

La opción **Cargar ejemplo**, disponible para el administrador con el inventario vacío, incorpora datos ficticios. El escenario de venta de cinco unidades del producto G01 al cliente C01 permite verificar el orden FEFO: dos unidades del lote CERCANO y tres del lote TARDIO, con un importe de USD 12,50. Quedan dos unidades vigentes y cuatro vencidas en sus respectivos lotes.

## Pruebas automatizadas

Desde la raíz del repositorio, con JDK 17 o superior:

```bash
mkdir build
javac -encoding UTF-8 -d build -sourcepath FarmaControl/src calidad/Pruebas.java
java -Djava.awt.headless=true -cp build Pruebas
```

Las pruebas utilizan un directorio temporal independiente de los datos habituales del programa.

- [Plan de pruebas](calidad/FarmaControl_Plan_de_pruebas.pdf)
- [Resultados registrados](calidad/resultado.txt)
- [Repositorio e historial de desarrollo](README.md)
