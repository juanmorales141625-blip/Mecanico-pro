package com.example.data.catalog

import com.example.data.model.AcademyLesson
import com.example.data.model.ElSalvadorSupplier
import com.example.data.model.PartCatalogItem
import com.example.data.model.QuizQuestion
import com.example.data.model.SafetyProtocolItem
import com.example.data.model.VideoTutorialItem

object AcademyAndSalvadorData {

    val academyLessons: List<AcademyLesson> = listOf(
        AcademyLesson(
            id = "beg_1", level = "Principiante", title = "1. Conoce tu motor, herramientas y elevación segura",
            durationMinutes = 12,
            objectives = listOf("Identificar fluidos y componentes básicos bajo el cofre", "Elegir llaves/dados sin barrer tornillos", "Elevar un auto con torres de seguridad"),
            contentBeginner = "Antes de aflojar tu primer tornillo: ubica batería, depósito de refrigerante (NO abrir en caliente), varilla de aceite, líquido de frenos y caja de fusibles. Usa dados de 6 puntas para tornillos duros y SIEMPRE apoya el vehículo sobre torres (burros) con calzas en las ruedas antes de trabajar debajo.",
            contentPro = "Revisión sistemática de vano motor: identificación de puntos de masa primarios, placa de código motor/VIN, etiquetas de refrigerante A/C y advertencias de alta tensión naranja en vehículos electrificados.",
            practicalExercise = "Abre el cofre de tu vehículo en frío, localiza el código de motor grabado o en etiqueta y anota la medida de llave necesaria para el borne de batería (típicamente 10mm).",
            quiz = QuizQuestion(
                "¿Cuál es la regla obligatoria antes de colocarte debajo de un vehículo levantado?",
                listOf("Dejar el gato hidráulico bien bombado", "Apoyar el peso sobre torres de seguridad y calzar ruedas", "Poner solo el freno de mano"),
                1, "El gato hidráulico solo sirve para subir el auto; únicamente las torres mecánicas certificadas deben sostenerlo."
            )
        ),
        AcademyLesson(
            id = "beg_2", level = "Principiante", title = "2. Cambio de aceite, filtros y revisión básica",
            durationMinutes = 15,
            objectives = listOf("Leer normas API/ILSAC y viscosidad SAE", "Cambiar aceite y filtro sin trasroscar el cárter", "Revisar batería y filtros de aire"),
            contentBeginner = "Nunca compres aceite solo por decir '20W-50 para todo'. Cada motor tiene holguras diseñadas para 0W-20, 5W-30, etc. Calienta 5 minutos el motor para que fluya mejor, retira el tapón de llenado arriba primero, drena por debajo, lubrica el sello de goma del filtro nuevo con aceite limpio y aprieta a mano + 3/4 de vuelta.",
            contentPro = "Cumplimiento de normas OEM (API SP, ILSAC GF-6, ACEA C2/C3 para DPF, VW 508.00, GM dexos1 Gen 3). Torque de tapón de cárter con arandela nueva (típicamente 25–38 Nm) y reinicio de intervalo de servicio.",
            practicalExercise = "Consulta la ficha técnica de tu vehículo en Mecánico Pro AI y anota su viscosidad exacta, capacidad en litros y referencia de filtro.",
            quiz = QuizQuestion(
                "¿Por qué se debe lubricar el empaque de goma del filtro de aceite nuevo antes de enroscarlo?",
                listOf("Para que no se pegue ni se doble al apretar y selle sin fugas", "Para aumentar la presión de aceite a 100 PSI", "No es necesario lubricarlo"),
                0, "Un empaque seco puede morderse al girar y causar fuga masiva de aceite al arrancar."
            )
        ),
        AcademyLesson(
            id = "int_1", level = "Intermedio", title = "3. Electricidad automotriz y Laboratorio de Multímetro",
            durationMinutes = 20,
            objectives = listOf("Diferenciar voltaje, resistencia y caída de voltaje", "Probar fusibles, relés y referencia de 5V", "Evitar errores con el modo Amperios"),
            contentBeginner = "La electricidad automotriz funciona con 12V de la batería y masa (tierra) a través de la carrocería y motor. Para saber si un cable está bueno, medir 'caída de voltaje' con el componente encendido es mucho mejor que medir continuidad. Y recuerda: jamás toques + y - con el multímetro en modo Amperios (10A).",
            contentPro = "Diagnóstico de divisores resistivos NTC, líneas de referencia regulada 5V compartidas, cálculo de resistencia de contacto mediante caída de mV y localización de fugas parasitarias (<50 mA) mediante tabla de caída en fusibles.",
            practicalExercise = "Entra al Laboratorio de Multímetro en Mecánico Pro AI y completa la simulación de Caída de Voltaje en Masa y Batería/Alternador.",
            quiz = QuizQuestion(
                "Si mides 0.85 V entre el borne negativo de la batería y el bloque del motor al dar arranque o encender cargas, ¿qué indica?",
                listOf("Todo está perfecto", "Hay una caída de voltaje excesiva por cable/terminal de masa oxidado o flojo", "El alternador está sobrecargando"),
                1, "Una masa sana bajo carga debe marcar menos de 0.10–0.20 V. 0.85 V indica resistencia grave en el retorno."
            )
        ),
        AcademyLesson(
            id = "int_2", level = "Intermedio", title = "4. Sensores, Inyección Electrónica y Ajustes de Combustible",
            durationMinutes = 22,
            objectives = listOf("Entender cómo trabajan CKP, CMP, MAF, MAP, ECT y O2", "Interpretar STFT y LTFT para diagnosticar P0171/P0172", "Comprobar antes de cambiar piezas"),
            contentBeginner = "Un código OBD2 como P0171 no significa 'cambia el sensor de oxígeno'. Significa que el sensor de oxígeno vio mucho aire o poca gasolina. Antes de gastar dinero, revisa mangueras rotas, limpia el MAF o mide la presión de gasolina.",
            contentPro = "Análisis de lazo cerrado (Closed Loop), suma STFT + LTFT en ralentí vs 2,500 RPM para diferenciar fugas de vacío de deficiencia de entrega de bomba, y correlación de respuesta AFR wideband vs Zirconio.",
            practicalExercise = "En el módulo Diagnóstico -> Lectura Manual, ingresa valores de prueba de referencia 5V y presión de combustible para interpretar los resultados.",
            quiz = QuizQuestion(
                "Si tienes código P0171 y el ajuste de combustible (LTFT) está en +24% en ralentí pero baja a +3% al acelerar a 2,500 RPM, ¿cuál es la causa más probable?",
                listOf("Fuga de vacío en admisión", "Bomba de gasolina totalmente quemada", "Batería descargada"),
                0, "En ralentí el vacío del múltiple es alto y succiona aire no medido; a mayores RPM el flujo de aire normal domina y la fuga proporcionalmente se reduce."
            )
        ),
        AcademyLesson(
            id = "pro_1", level = "Profesional", title = "5. Osciloscopio Automotriz, Redes CAN/LIN y Correlación CKP/CMP",
            durationMinutes = 25,
            objectives = listOf("Configurar base de tiempo y trigger para señales automotrices", "Medir resistencia e integridad de bus CAN", "Detectar desgaste de cadena sin desarmar motor"),
            contentBeginner = "El osciloscopio dibuja la electricidad en el tiempo como un electrocardiograma del motor. Donde un multímetro solo muestra un promedio, el osciloscopio revela si falta un diente en la señal del cigüeñal o si la bobina tiene fuga de chispa.",
            contentPro = "Análisis dual CKP+CMP para verificar elongación de cadena de distribución, medición diferencial CAN-H/CAN-L (60 Ω terminal total en reposo, espejo 2.5±1.0V), y diagnóstico de pico inductivo + pintle hump en inyectores.",
            practicalExercise = "Abre el Laboratorio de Osciloscopio, selecciona la forma de onda CAN Bus y compara el trazo normal frente a una captura CSV.",
            quiz = QuizQuestion(
                "Con la batería desconectada, mides exactamente 120 Ω entre los pines 6 y 14 del conector OBD2 (red CAN de alta velocidad). ¿Qué significa?",
                listOf("El bus CAN está perfecto", "Hay un circuito abierto en el bus o uno de los dos módulos terminadores de 120 Ω está desconectado/abierto", "Hay un cortocircuito directo entre CAN-H y CAN-L"),
                1, "Dos resistencias de 120 Ω en paralelo deben dar 60 Ω. Leer 120 Ω indica que solo estás viendo una resistencia (rama abierta)."
            )
        ),
        AcademyLesson(
            id = "pro_2", level = "Profesional", title = "6. Seguridad en Híbridos, Eléctricos (HV) y Diagnóstico Avanzado",
            durationMinutes = 18,
            objectives = listOf("Identificar arquitectura HV de 200V–800V DC", "Ejecutar protocolo de desenergización (LOTO)", "Diferenciar fallas de batería 12V vs batería HV"),
            contentBeginner = "Los cables de color NARANJA en carros híbridos y eléctricos llevan voltaje mortal (200V a 800V DC). Nunca los cortes, perfores ni toques sin capacitación certificada y guantes dieléctricos probados.",
            contentPro = "Procedimiento LOTO: retiro de llave inteligente a >5m, desconexión auxiliar 12V, uso de guantes Clase 0 (1,000V) con prueba de aire, retiro de Service Plug, espera 10 minutos de descarga de capacitores del inversor y verificación 'Zero Potential' con multímetro CAT III/IV 1000V.",
            practicalExercise = "Revisa el Centro de Seguridad dentro de Mecánico Pro AI y verifica las herramientas CAT III/IV obligatorias para vehículos electrificados.",
            quiz = QuizQuestion(
                "¿Qué indican los cables de color naranja brillante dentro de un vehículo híbrido o 100% eléctrico?",
                listOf("Líneas de alta tensión peligrosa (200V–800V DC)", "Mangueras de aire acondicionado", "Cables de audio del radio"),
                0, "El estándar internacional SAE/ISO identifica todo cableado de alta tensión en color naranja."
            )
        )
    )

    val videoTutorials: List<VideoTutorialItem> = listOf(
        VideoTutorialItem(
            id = "vid_1", title = "Cómo usar un multímetro automotriz desde cero (Voltaje, Ohms y Continuidad)",
            channel = "Búsqueda Educativa YouTube (Español)", language = "Español", duration = "15–20 min",
            description = "Guía práctica en español para principiantes sobre cómo medir batería, fusibles, caídas de voltaje y sensores sin dañar el multímetro.",
            toolsNeeded = listOf("Multímetro digital", "Puntas de prueba"),
            vehicleTag = "Universal (2000–2026)", brandTag = "Todas", yearTag = "2000–2026",
            engineTag = "Todos", obdTag = "P0562", repairType = "Electricidad", difficulty = "Principiante",
            externalUrl = "https://www.youtube.com/results?search_query=como+usar+multimetro+automotriz+desde+cero+espanol",
            spanishNotes = "Enlace directo a tutoriales gratuitos en español en YouTube."
        ),
        VideoTutorialItem(
            id = "vid_2", title = "Diagnóstico real código P0300 y P0301 (Fallo de encendido / Misfire) sin adivinar",
            channel = "Búsqueda Educativa YouTube (Español)", language = "Español", duration = "12–18 min",
            description = "Cómo probar bujías, intercambiar bobinas COP y revisar pulsos de inyector paso a paso.",
            toolsNeeded = listOf("Escáner OBD2", "Dado bujías", "Dado 10mm", "Multímetro"),
            vehicleTag = "Toyota Corolla / Honda Civic / Hyundai Elantra", brandTag = "Toyota", yearTag = "2010–2024",
            engineTag = "2ZR-FE / 4-Cil", obdTag = "P0300", repairType = "Encendido", difficulty = "Intermedio",
            externalUrl = "https://www.youtube.com/results?search_query=diagnostico+codigo+P0300+P0301+bobinas+bujias+espanol",
            spanishNotes = "Prioriza demostraciones de prueba de intercambio de bobina antes de comprar repuestos."
        ),
        VideoTutorialItem(
            id = "vid_3", title = "Código P0171 Mezcla Pobre: Prueba de humo casera y limpieza de sensor MAF",
            channel = "Búsqueda Educativa YouTube (Español)", language = "Español", duration = "14 min",
            description = "Cómo detectar fugas de vacío en admisión, revisar ajustes STFT/LTFT y limpiar correctamente el sensor MAF.",
            toolsNeeded = listOf("Escáner OBD2", "Spray MAF Cleaner"),
            vehicleTag = "Toyota / Nissan / Ford / VW", brandTag = "Nissan", yearTag = "2005–2024",
            engineTag = "Gasolina MPI/GDI", obdTag = "P0171", repairType = "Admisión", difficulty = "Intermedio",
            externalUrl = "https://www.youtube.com/results?search_query=codigo+P0171+mezcla+pobre+fuga+vacio+sensor+MAF+espanol",
            spanishNotes = "Explicación clara de parámetros Fuel Trim en español."
        ),
        VideoTutorialItem(
            id = "vid_4", title = "Cambio de aceite de transmisión CVT y nivel por temperatura (Toyota / Honda / Nissan)",
            channel = "Búsqueda Educativa YouTube (Español)", language = "Español", duration = "18 min",
            description = "Procedimiento correcto de drenado, llenado con fluido CVT OEM y verificación de nivel por rebose térmico.",
            toolsNeeded = listOf("Escáner OBD2", "Bomba manual de llenado", "Llave Allen/Dados"),
            vehicleTag = "Corolla CVT / Civic HCF-2 / Sentra", brandTag = "Honda", yearTag = "2014–2025",
            engineTag = "CVT", obdTag = "P0700", repairType = "Mantenimiento", difficulty = "Intermedio",
            externalUrl = "https://www.youtube.com/results?search_query=cambio+aceite+transmision+CVT+nivel+temperatura+espanol",
            spanishNotes = "Incluye advertencia crítica sobre temperatura exacta de medición."
        ),
        VideoTutorialItem(
            id = "vid_5", title = "Cómo probar sensor CKP (Cigüeñal) y CMP con multímetro y osciloscopio",
            channel = "Búsqueda Educativa YouTube (Español)", language = "Español", duration = "20 min",
            description = "Diferencias entre sensor inductivo de 2 cables y efecto Hall de 3 cables, pruebas en banco y en vehículo.",
            toolsNeeded = listOf("Multímetro", "Osciloscopio", "Backprobes"),
            vehicleTag = "Multimarca", brandTag = "Hyundai", yearTag = "2008–2025",
            engineTag = "Gasolina / Diésel", obdTag = "P0335", repairType = "Sensores", difficulty = "Profesional",
            externalUrl = "https://www.youtube.com/results?search_query=como+probar+sensor+CKP+y+CMP+multimetro+osciloscopio+espanol",
            spanishNotes = "Ideal para fallas de 'da marcha pero no enciende'."
        ),
        VideoTutorialItem(
            id = "vid_6", title = "Diagnóstico de Red CAN Bus automotriz (Pines 6 y 14 OBD2 y código U0100)",
            channel = "ScannerDanner / Búsqueda Técnica", language = "Inglés / Subtítulos ES", duration = "22 min",
            description = "Medición de resistencia 60 ohmios, detección de cortocircuitos en CAN-H/CAN-L y análisis en osciloscopio.",
            toolsNeeded = listOf("Multímetro", "Osciloscopio 2 canales"),
            vehicleTag = "Redes CAN 2008–2026", brandTag = "Volkswagen", yearTag = "2008–2026",
            engineTag = "Red CAN", obdTag = "U0100", repairType = "Electrónica Avanzada", difficulty = "Profesional",
            externalUrl = "https://www.youtube.com/results?search_query=diagnostico+red+CAN+bus+automotriz+60+ohmios+U0100+espanol",
            spanishNotes = "Resumen en español: verifica siempre batería desconectada antes de medir 60 Ω entre pin 6 y 14; en YouTube activa subtítulos automáticos al español si el video técnico está en inglés."
        )
    )

    val salvadorSuppliers: List<ElSalvadorSupplier> = listOf(
        ElSalvadorSupplier(
            id = "sv_super", name = "Super Repuestos", department = "Nacional (SV)",
            city = "San Salvador, Santa Tecla, Soyapango, Santa Ana, San Miguel",
            addressSummary = "Red de sucursales a nivel nacional (ej. Bulevar Venezuela, Los Próceres, Merliot)",
            phone = "2520-5500", websiteUrl = "https://www.superrepuestos.com/",
            specialties = listOf("Sensores", "Frenos", "Suspensión", "Filtros", "Aceites", "Bobinas", "Baterías", "Herramientas"),
            gradesOffered = listOf("Equivalente OE (Denso, Bosch, NGK, Gates, KYB)", "Alternativo garantizado"),
            verificationNote = "Confirmar disponibilidad por sucursal y código VIN vía teléfono o sitio web oficial."
        ),
        ElSalvadorSupplier(
            id = "sv_impresa", name = "Impresa Repuestos", department = "Nacional (SV)",
            city = "San Salvador, Mejicanos, Lourdes, Santa Ana, San Miguel, Sonsonate",
            addressSummary = "Múltiples sucursales (ej. Calle Gerardo Barrios, Bulevar del Ejército, Autopista Norte)",
            phone = "2278-9999", websiteUrl = "https://www.impresarepuestos.com/",
            specialties = listOf("Motores", "Empaques", "Bombas de agua/gasolina", "Frenos", "Suspensión", "Eléctrico", "Lubricantes"),
            gradesOffered = listOf("Original / OEM (según marca)", "Equivalente Tier-1", "Alternativo económico"),
            verificationNote = "Cotizar llevando tarjeta de circulación (VIN/código de motor) para evitar cambios por versión."
        ),
        ElSalvadorSupplier(
            id = "sv_econoparts", name = "Econoparts", department = "San Salvador / Nacional",
            city = "San Salvador, Santa Tecla, San Miguel, Santa Ana",
            addressSummary = "Sucursales principales en Área Metropolitana de San Salvador y oriente/occidente",
            phone = "2260-8000", websiteUrl = "https://www.econoparts.com.sv/",
            specialties = listOf("Filtros", "Aceites", "Frenos", "Suspensión", "Sensores", "Refrigeración"),
            gradesOffered = listOf("Equivalente", "Alternativo"),
            verificationNote = "Verificar existencia exacta y garantía por escrito en factura antes de instalar."
        ),
        ElSalvadorSupplier(
            id = "sv_grupoq", name = "Grupo Q / Autopits (Repuestos OEM)", department = "San Salvador / Nacional",
            city = "San Salvador, Santa Elena, Santa Ana, San Miguel",
            addressSummary = "Distribuidor autorizado de marcas (Hyundai, Nissan, Chevrolet, Jeep, RAM, Chery, Mazda)",
            phone = "2275-1500", websiteUrl = "https://www.grupoq.com/",
            specialties = listOf("Repuestos Originales OEM", "Fluidos CVT/ATF/DCT originales", "Sensores críticos", "Módulos"),
            gradesOffered = listOf("Original OEM de agencia"),
            verificationNote = "Recomendado para fluidos de transmisión CVT/DCT, sensores CKP/CMP críticos y piezas de carrocería/motor con VIN."
        ),
        ElSalvadorSupplier(
            id = "sv_excel", name = "Excel Repuestos / Excel Automotriz (OEM)", department = "San Salvador / Nacional",
            city = "San Salvador, Santa Tecla, Soyapango, Santa Ana, San Miguel",
            addressSummary = "Distribuidor autorizado (Toyota, Mitsubishi, Kia, BMW, Ford)",
            phone = "2210-4200", websiteUrl = "https://excelautomotriz.com/el-salvador/",
            specialties = listOf("Originales Toyota/Kia/Mitsubishi/Ford", "Toyota ATF WS / CVT FE / SLLC", "Filtros OEM"),
            gradesOffered = listOf("Original OEM de agencia"),
            verificationNote = "Indispensable para fluidos específicos Toyota WS / CVT FE / Honda HCF-2 y retenes originales."
        ),
        ElSalvadorSupplier(
            id = "sv_freund", name = "Freund / Vidrí (Herramientas y Equipos)", department = "Nacional (SV)",
            city = "San Salvador, Santa Tecla, Soyapango, Santa Ana, San Miguel",
            addressSummary = "Ferreterías y centros técnicos a nivel nacional",
            phone = "2210-1000", websiteUrl = "https://www.freundferreteria.com/",
            specialties = listOf("Llaves combinadas", "Juegos de dados", "Torquímetros", "Gatos y torres de seguridad", "Multímetros"),
            gradesOffered = listOf("Herramienta profesional y básica (Stanley, DeWalt, Truper, Fluke/equivalentes)"),
            verificationNote = "Verificar capacidad en toneladas de torres/gatos antes de comprar."
        )
    )

    val partsCatalog: List<PartCatalogItem> = listOf(
        PartCatalogItem("p_ckp", "Sensor de Posición de Cigüeñal (CKP)", "Sensores",
            "Toyota Corolla 2ZR / Hilux 1GD / Hyundai Elantra G4NA / Nissan NP300",
            "OEM Agencia (Denso/Hitachi/Hyundai Mobis)", "Denso / Bosch / Hitachi / NTK", "Genérico aftermarket",
            "6 a 12 meses (OEM/Tier-1); 30–90 días (alternativo)", "$35 – $115 USD (Referencia estimada — confirmar con VIN)",
            listOf("sv_super", "sv_impresa", "sv_grupoq", "sv_excel")),
        PartCatalogItem("p_oil_filter", "Filtro de Aceite + 5 Cuartos Aceite Sintético API SP", "Aceites y Filtros",
            "0W-20 / 5W-30 según especificación exacta del motor",
            "Toyota / Honda / Hyundai OEM", "Mobil 1 / Castrol Edge / Valvoline / Wix / Mann", "Filtros estándar + aceite mineral (no usar en GDI/Turbo)",
            "Según intervalo de cambio (5,000–8,000 km)", "$38 – $75 USD (Referencia estimada — confirmar viscosidad)",
            listOf("sv_super", "sv_impresa", "sv_econoparts", "sv_excel")),
        PartCatalogItem("p_coils", "Bobina de Encendido Individual (COP)", "Bobinas y Encendido",
            "Toyota / Honda / VW TSI / Hyundai / Nissan",
            "Denso / Bosch / VW OEM", "Denso / NGK / Hitachi / Delphi", "Bobinas económicas sin marca",
            "6 a 12 meses en marca Tier-1", "$32 – $95 USD c/u (Referencia estimada)",
            listOf("sv_super", "sv_impresa", "sv_econoparts")),
        PartCatalogItem("p_pads", "Juego Pastillas de Freno Delanteras (Cerámica)", "Frenos",
            "Sedanes, SUVs y Pickups 2000–2026",
            "OEM Agencia / Akebono / Advics", "Brembo / Akebono / Wagner / TRW / Bosch", "Semimetálicas económicas",
            "Garantía contra defectos de fabricación", "$28 – $85 USD el juego (Referencia estimada)",
            listOf("sv_super", "sv_impresa", "sv_econoparts")),
        PartCatalogItem("p_fuel_pump", "Módulo / Pila Bomba de Combustible", "Bombas",
            "Sistemas EFI multipunto (3–4 bar)",
            "Denso / Bosch / Walbro OEM", "Denso / Delphi / Airtex / Bosch", "Repuesto solo pila genérica",
            "3 a 12 meses (exige tanque limpio y filtro nuevo)", "$45 – $220 USD según pila vs módulo completo",
            listOf("sv_super", "sv_impresa", "sv_grupoq")),
        PartCatalogItem("p_cvt_fluid", "Fluido de Transmisión Específico (WS / HCF-2 / SP-IV / NS-3)", "Transmisiones",
            "Transmisiones Automáticas, CVT y DCT (NO usar universal sin verificar)",
            "Toyota WS / Honda HCF-2 / Nissan NS-3 / Hyundai SP-IV", "Idemitsu / Aisin / Valvoline específico aprobado", "NO RECOMENDADO aceite 'todo uso' si no cumple norma exacta",
            "Sellado de fábrica", "$14 – $28 USD por litro/cuarto (Referencia estimada)",
            listOf("sv_excel", "sv_grupoq", "sv_super")),
        PartCatalogItem("p_battery", "Batería Automotriz 12V (Estándar / EFB / AGM)", "Componentes Eléctricos",
            "Grupos 35, 24F, 51R, H5/H6 AGM",
            "Batería AGM/EFB homologada (vehículos Start-Stop)", "LTH / Record / Bosch / ACDelco / Varta", "Batería plomo estándar (prohibida en carros con Start-Stop/AGM)",
            "12 a 36 meses prorrateados según línea", "$85 – $240 USD (Referencia estimada)",
            listOf("sv_super", "sv_impresa", "sv_econoparts")),
        PartCatalogItem("p_tools_kit", "Kit Inicial: Juego de Dados + Torquímetro + Torres 3T + Multímetro", "Herramientas",
            "Taller doméstico o mecánico aprendiz",
            "Fluke / Craftsman / GearWrench", "Stanley / DeWalt / Truper Pro", "Herramienta básica ligera",
            "Garantía del distribuidor", "$95 – $220 USD kit completo (Referencia estimada)",
            listOf("sv_freund", "sv_super"))
    )

    val safetyProtocols: List<SafetyProtocolItem> = listOf(
        SafetyProtocolItem(
            id = "saf_hv", systemName = "Vehículos Híbridos, Eléctricos y Baterías de Alta Tensión (HV)",
            severity = "PELIGRO MORTAL (200V – 800V DC)",
            risks = "Electrocución fatal, arco eléctrico y quemaduras térmicas en cables de color NARANJA, inversor o batería HV.",
            mandatoryPrecautions = listOf(
                "No cortar, perforar ni desconectar cables naranjas sin certificación HV.",
                "Usar guantes dieléctricos Clase 0 (1,000V) probados antes de cada uso y herramientas aisladas IEC 60900.",
                "Alejar la llave inteligente >5 metros, desconectar batería 12V, retirar Service Plug y esperar 10 minutos."
            ),
            neverDo = "Nunca trabajar en sistemas HV con manos húmedas, joyas metálicas ni multímetros por debajo de CAT III 1000V.",
            whenCallPro = "Obligatorio técnico certificado en alta tensión para cualquier apertura de paquete HV, inversor o compresor eléctrico de A/C."
        ),
        SafetyProtocolItem(
            id = "saf_srs", systemName = "Bolsas de Aire (Airbags SRS) y Pretensores",
            severity = "ALTO RIESGO EXPLOSIVO",
            risks = "Detonación accidental de cargas pirotécnicas capaz de causar fracturas o lesiones graves.",
            mandatoryPrecautions = listOf(
                "Desconectar borne negativo de batería y esperar 10 minutos antes de desconectar conectores AMARILLOS.",
                "Colocar módulos de airbag retirados siempre con la cara de despliegue hacia arriba."
            ),
            neverDo = "NUNCA medir resistencia (Ω) con multímetro en las líneas de detonadores ni enseñar a anular/puentear airbags con resistencias.",
            whenCallPro = "Si hubo despliegue previo o falla interna del módulo SRS, acudir a especialista calificado."
        ),
        SafetyProtocolItem(
            id = "saf_fuel", systemName = "Combustible a Alta Presión (GDI / Diésel Common Rail)",
            severity = "ALTO RIESGO DE INYECCIÓN Y FUEGO",
            risks = "Rieles GDI (150–350 bar) y Common Rail (hasta 2,200+ bar) pueden inyectar combustible bajo la piel o causar incendio.",
            mandatoryPrecautions = listOf(
                "Confirmar descenso de presión en escáner (0–5 bar) y esperar al menos 10 minutos tras apagar el motor.",
                "Tener extintor ABC/CO2 a mano y cero fuentes de chispas."
            ),
            neverDo = "Jamás buscar fugas en tuberías de alta presión pasando los dedos o la mano.",
            whenCallPro = "Si persiste fuga en tubería rígida de alta presión o bomba HPFP, usar servicio especializado."
        ),
        SafetyProtocolItem(
            id = "saf_lift", systemName = "Elevación y Trabajos Debajo del Automóvil",
            severity = "RIESGO DE APLASTAMIENTO",
            risks = "Falla repentina de sellos del gato hidráulico o deslizamiento del vehículo.",
            mandatoryPrecautions = listOf(
                "Estacionar en suelo plano y firme, aplicar freno de mano y colocar calzas (cuñas) en las ruedas contrarias.",
                "Sostener siempre el chasis sobre torres de seguridad (burros) certificadas."
            ),
            neverDo = "NUNCA trabajar debajo de un vehículo sostenido únicamente por un gato hidráulico, bloques de concreto o madera inestable.",
            whenCallPro = "Si el piso está inclinado o no cuentas con torres de carga adecuadas, no procedas."
        ),
        SafetyProtocolItem(
            id = "saf_cool", systemName = "Sistemas de Refrigeración Calientes",
            severity = "QUEMADURAS GRAVES POR VAPOR",
            risks = "El refrigerante presurizado a >100°C hierve explosivamente al destapar el radiador o depósito.",
            mandatoryPrecautions = listOf(
                "Esperar a que la manguera superior esté tibia/fría al tacto antes de abrir.",
                "Cubrir el tapón con un paño grueso y girar suavemente solo al primer tope si se libera presión residual."
            ),
            neverDo = "Nunca abrir el tapón con motor caliente ni agregar agua fría de golpe a un motor recalentado (raja culata/bloque).",
            whenCallPro = "Si hay sobrecalentamiento severo con fuga en culata, detener marcha y remolcar."
        ),
        SafetyProtocolItem(
            id = "saf_abs_start", systemName = "Frenos ABS, Arranque y Sistema de Carga",
            severity = "RIESGO MECÁNICO Y ELÉCTRICO",
            risks = "Pérdida de frenos tras purga mal hecha, atrapamiento en correas girando o explosión de batería por chispas.",
            mandatoryPrecautions = listOf(
                "Desconectar borne negativo antes de intervenir alternador o motor de arranque.",
                "Asegurar palanca en Parking/Neutro y freno de mano firme antes de dar arranque desde el vano motor.",
                "Probar pedal de freno firme y marcha lenta segura tras cualquier trabajo en ABS/pastillas."
            ),
            neverDo = "No desconectar la batería con motor encendido ni desactivar sistemas ABS/VSC para circular.",
            whenCallPro = "Si el pedal se va al fondo tras purgar módulo ABS, se requiere purga electrónica con escáner bidireccional en taller."
        )
    )
}
