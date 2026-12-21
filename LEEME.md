# Caja Pirotecnia: proyecto Android (prototipo local)

## Qué incluye
- Aplicación Android Java, datos en SQLite mediante `SQLiteOpenHelper`.
- Alta de productos con código automático, nombre, tipo de venta (pieza, paquete, ambos), precios y selección de foto.
- Generación visual de QR, lectura de QR mediante cámara con ZXing.
- Consulta del precio antes de agregar al carrito, cobro y reportes locales.

## Qué falta antes de usarlo en 3 celulares para ventas reales
- Sincronización en nube, resolución de conflictos y códigos globalmente únicos. Actualmente los códigos P0001, etc., pueden repetirse entre celulares.
- Autenticación y autorización reales. El selector de administrador/vendedor es solo demostrativo.
- Respaldo, restauración, manejo de fotos en interfaz de caja, edición/borrado, impresión de QR y pruebas de integración.
- Pruebas de compilación y funcionamiento en Samsung/OPPO. No se ha generado ni validado un APK aquí.

## Compilar paso a paso
1. En una computadora instala Android Studio desde https://developer.android.com/studio (no en el celular).
2. Descomprime este ZIP. En Android Studio elige **Open** y selecciona la carpeta `CajaPirotecniaAndroid`.
3. Permite que Gradle descargue el plugin Android, las dependencias ZXing y el SDK 35. Necesitas internet en la computadora.
4. Si Android Studio pide instalar componentes del SDK, acepta. Usa JDK 17 (incluido en Android Studio).
5. Abre **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
6. El archivo de prueba, si compila, estará en `app/build/outputs/apk/debug/app-debug.apk`.
7. Copia ese APK a tu Samsung/OPPO y permite instalar aplicaciones de esa fuente si Android lo solicita.
8. Antes de vender, verifica registro, QR, cámara, cierre/reapertura, persistencia de ventas y reportes. No uses esta versión como sistema definitivo de 3 celulares.

**Aviso:** Es un proyecto fuente de prototipo, no una APK lista para instalar. No incluye `gradlew` ni el wrapper binario; Android Studio puede requerir configurar Gradle 8.9 localmente si no lo detecta.
