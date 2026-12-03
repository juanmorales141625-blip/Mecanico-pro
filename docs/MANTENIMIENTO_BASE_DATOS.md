# Guía de Administración y Ampliación de la Base de Datos

## 1. Ampliar marcas y modelos sin recompilar (dentro de la app)
La entidad Room `CustomCatalogVehicleEntity` (`custom_catalog_vehicles`) permite que cualquier usuario o administrador agregue nuevas marcas, modelos, códigos de motor y especificaciones de aceite desde **Mi Garaje -> Agregar marca**.

## 2. Ampliar el catálogo técnico en código fuente
Los archivos de datos modulares están separados de la interfaz en `app/src/main/java/com/example/data/catalog/`:
- `VehicleCatalogData.kt`: Lista `allBrands` y `detailedTemplates` (especificaciones de aceite, CVT/ATF/DCT, refrigerante, bujías, batería y diferencias entre versiones).
- `DiagnosticCatalogData.kt`: Códigos OBD2 (`obd2Codes`), árboles de síntomas (`symptomTrees`) y umbrales de evaluación (`evaluateManualReadings`).
- `TechnicalLibraryData.kt`: Sensores (`sensorsAndParts`), pruebas de multímetro (`multimeterGuides`), formas de onda (`oscilloscopeWaveforms`), circuitos (`wiringCircuits`), sistemas explotados (`explodedSystems`) y herramientas (`toolsCatalog`).
- `AcademyAndSalvadorData.kt`: Lecciones y evaluaciones (`academyLessons`), videos gratuitos (`videoTutorials`), proveedores y repuestos de El Salvador (`salvadorSuppliers`, `partsCatalog`) y protocolos de seguridad (`safetyProtocols`).

## 3. Reglas de integridad técnica
- No incluir pines ni colores de cables específicos de un vehículo salvo que estén verificados en documentación técnica autorizada.
- Nunca recomendar aceites universales para transmisiones CVT/DCT sin confirmar la norma OEM.
- Todo enlace de video debe apuntar a la fuente original autorizada (YouTube) sin republicar contenido protegido.
