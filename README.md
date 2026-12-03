# Mecánico Pro AI

Plataforma automotriz multimarca gratuita de código abierto para diagnóstico inteligente, comprobación eléctrica con instrumentos, diagramas interactivos, mantenimiento preventivo, repuestos en El Salvador y academia mecánica.

## Principio Fundamental de Gratuidad
- 100% gratuito para los usuarios.
- Sin suscripciones, membresías, funciones bloqueadas ni claves API privadas incrustadas.
- Almacenamiento local gratuito con **Room (SQLite)** y **DataStore**.
- Decodificador VIN en vivo mediante la **API pública gratuita NHTSA vPIC** (`https://vpic.nhtsa.dot.gov/api/`) con respaldo local WMI offline.

## Módulos Implementados
1. **Selección Global de Vehículos (2000–2026) y Mi Garaje**: 90+ marcas (japonesas, coreanas, estadounidenses, alemanas, europeas, chinas y otras), decodificador VIN, comparación de versiones y catálogo extensible desde la app.
2. **Tres Sistemas de Diagnóstico**:
   - **A. Código OBD2**: Causas, sensores, ubicación, circuito, pruebas antes de cambiar piezas, valores técnicos y repuestos compatibles.
   - **B. Lectura Manual**: Evaluación de batería, arranque, alternador, referencia 5V, caída en masa, consumo parasitario, presión de combustible y temperatura ECT.
   - **C. Síntomas**: 11 árboles guiados con preguntas clave.
3. **Mecánico AI (Voz, Cámara y Photo Picker)**: Arquitectura modular (`AutomotiveAiRepository`) con motor local offline y soporte para dictado por voz (`SpeechRecognizer`), lectura en voz (`TextToSpeech`), cámara y selector de fotos (`PickVisualMedia`). *(Nota: las funciones generativas en la nube con Gemini requieren habilitar Firebase AI Logic).*
4. **Conexión Real de Equipos**: Escáner OBD2 Bluetooth Classic SPP (ELM327), Wi-Fi TCP (`192.168.0.10:35000`), detector USB Host OTG y directorio de compatibilidad.
5. **Biblioteca Técnica y Laboratorios**:
   - Fichas de sensores (CKP, CMP, MAF, MAP, TPS, ECT, IAT, O2/AFR, ABS, KS, FRP, EOP, COP, Alternador).
   - Laboratorio y Simulador de Multímetro (15 pruebas).
   - Osciloscopio interactivo + importador de capturas CSV/TXT.
   - Diagramas eléctricos trazables y diagramas mecánicos explotados interactivos.
   - Aceites, transmisiones (CVT/ATF/DCT/MT) y catálogo de herramientas.
6. **Repuestos en El Salvador y Calculadora de Costos**: Directorio de proveedores en El Salvador, comparación Original/Equivalente/Alternativo y calculadora DIY vs Taller multimoneda.
7. **Academia Gratuita, Videoteca Mecánica, Historial Exportable y Centro de Seguridad**.

## Instalación y Compilación Android
1. Abrir el proyecto en Android Studio o usar Gradle CLI:
   ```bash
   gradle :app:assembleDebug
   gradle :app:testDebugUnitTest
   ```
2. El APK de depuración se genera en `app/build/outputs/apk/debug/app-debug.apk`.
3. Para generar AAB de distribución: `gradle :app:bundleRelease`.
