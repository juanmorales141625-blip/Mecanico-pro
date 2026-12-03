package com.example.data.catalog

import com.example.data.model.ExplodedPartCallout
import com.example.data.model.ExplodedSystemSpec
import com.example.data.model.MultimeterTestGuide
import com.example.data.model.OscilloscopeWaveformSpec
import com.example.data.model.SensorPartSpec
import com.example.data.model.SensorPinSpec
import com.example.data.model.ToolGuideItem
import com.example.data.model.WiringCircuitSpec
import com.example.data.model.WiringEdge
import com.example.data.model.WiringNode
import kotlin.math.PI
import kotlin.math.sin

object TechnicalLibraryData {

    val sensorsAndParts: List<SensorPartSpec> = listOf(
        SensorPartSpec(
            id = "ckp", name = "Sensor de Posición del Cigüeñal (CKP)", shortCode = "CKP",
            category = "Sensores de Motor",
            functionBeginner = "Le indica a la computadora exactamente qué tan rápido gira el motor y dónde está cada pistón para disparar la chispa e inyectar gasolina.",
            functionPro = "Transductor inductivo (VR) o de efecto Hall que lee los dientes de la rueda fónica (ej. 36-2 o 60-2) para calcular RPM y PMS (TDC).",
            typicalLocation = "Parte inferior del bloque motor junto a la polea damper o campana de transmisión/volante.",
            connectorType = "2 pines (Inductivo) o 3 pines (Efecto Hall)", pinCount = 3,
            pins = listOf(
                SensorPinSpec("Pin 1", "Alimentación Vcc (Solo Hall)", "5.0 V o 12.0 V según vehículo", "Consultar esquema OEM por VIN"),
                SensorPinSpec("Pin 2", "Señal CKP", "Onda cuadrada 0–5V (Hall) o >0.5V AC al girar (Inductivo)", "Consultar esquema OEM"),
                SensorPinSpec("Pin 3", "Masa de sensores / Blindaje", "< 50 mV respecto a negativo batería", "Consultar esquema OEM")
            ),
            powerSupply = "5V o 12V (Hall) / Sin alimentación externa (Inductivo 2 hilos)",
            groundSpec = "Masa limpia ECU (< 0.05 V de caída)",
            signalType = "Señal pulsátil con diente faltante (gap de referencia)",
            testProcedure = listOf(
                "Verificar primero RPM en escáner al dar arranque.",
                "Inductivo (2 pines): medir resistencia (400–2,500 Ω típico) y voltaje AC al girar el motor.",
                "Efecto Hall (3 pines): medir alimentación, masa y alternancia 0–5V girando polea a mano o con osciloscopio."
            ),
            toolsRequired = listOf("Dado 10mm con extensión", "Multímetro True-RMS", "Osciloscopio (ideal)", "Escáner OBD2"),
            removalSteps = listOf(
                "Desconectar negativo de batería si está cerca del motor de arranque.",
                "Liberar seguro del conector eléctrico sin jalar los cables.",
                "Retirar tornillo de fijación (usualmente 10mm) y extraer sensor girando suave."
            ),
            installationSteps = listOf(
                "Limpiar cara de asiento e inspeccionar O-ring nuevo lubricado ligeramente con aceite de motor.",
                "Asentar al ras sin golpear, apretar tornillo al torque especificado y verificar arranque/RPM."
            ),
            oemReferenceNote = "El número OEM exacto varía por código de motor (ej. Toyota 90919-05060 en 2ZR). Confirmar por VIN.",
            alternativeBrands = listOf("Denso", "Bosch", "Hitachi", "NGK/NTK", "Delphi"),
            compatibilityNote = "Inductivo y Hall NO son intercambiables aunque la forma externa se parezca."
        ),
        SensorPartSpec(
            id = "cmp", name = "Sensor de Posición del Árbol de Levas (CMP)", shortCode = "CMP",
            category = "Sensores de Motor",
            functionBeginner = "Identifica en qué cilindro toca la chispa y la inyección secuencial, además de vigilar la sincronización VVT.",
            functionPro = "Sensor Hall o MRE que detecta muescas en el árbol de levas para fase de 720° y retroalimentación de avance VVT-i/VTC.",
            typicalLocation = "Tapa de válvulas o parte superior/trasera de la culata.",
            connectorType = "3 pines (típico Hall) o 2 pines (Inductivo antiguo)", pinCount = 3,
            pins = listOf(
                SensorPinSpec("Pin 1", "Alimentación Vcc", "5.0 V o 12.0 V con ignición ON", "Según diagrama del modelo"),
                SensorPinSpec("Pin 2", "Señal de Fase CMP", "Onda cuadrada 0–5V", "Según diagrama del modelo"),
                SensorPinSpec("Pin 3", "Masa de sensores", "< 50 mV", "Según diagrama del modelo")
            ),
            powerSupply = "5V o 12V regulada", groundSpec = "Masa de sensores ECU", signalType = "Digital cuadrada (fase)",
            testProcedure = listOf(
                "Comprobar presencia de 5V/12V y masa en el conector desconectado.",
                "Conectar backprobe en pin de señal y verificar transición 0V <-> 5V al girar motor.",
                "Comparar correlación CKP vs CMP en osciloscopio para descartar cadena estirada."
            ),
            toolsRequired = listOf("Llave o dado 10mm", "Multímetro", "Osciloscopio 2 canales"),
            removalSteps = listOf("Desenchufar conector con pestaña presionada", "Retirar perno 10mm", "Extraer sensor"),
            installationSteps = listOf("Verificar limpieza de O-ring", "Instalar sin forzar", "Borrar DTC y probar arranque"),
            oemReferenceNote = "En motores DOHC con doble VVT hay 2 sensores CMP (Admisión y Escape).",
            alternativeBrands = listOf("Denso", "Hitachi", "Bosch", "NTK"),
            compatibilityNote = "Un código P0340 puede ser cadena de tiempo estirada y no necesariamente el sensor CMP."
        ),
        SensorPartSpec(
            id = "maf", name = "Sensor de Flujo Masivo de Aire (MAF)", shortCode = "MAF",
            category = "Sensores de Admisión",
            functionBeginner = "Mide el peso real del aire que entra al motor para calcular cuánta gasolina inyectar.",
            functionPro = "Sensor de hilo/película caliente (Hot-Wire) con salida analógica (0.5–4.5V) o frecuencia digital (Hz) + sensor IAT integrado.",
            typicalLocation = "Ducto de admisión inmediatamente después de la caja del filtro de aire.",
            connectorType = "4 o 5 pines (frecuentemente incluye IAT)", pinCount = 5,
            pins = listOf(
                SensorPinSpec("Pin 1", "Alimentación +12V o 5V", "12.0V o 5.0V según diseño", "Verificar esquema"),
                SensorPinSpec("Pin 2", "Masa MAF", "< 50 mV", "Verificar esquema"),
                SensorPinSpec("Pin 3", "Señal MAF", "~0.7–1.2V en ralentí / hasta 4.2V a plena carga (o kHz)", "Verificar esquema"),
                SensorPinSpec("Pin 4", "Señal IAT integrada", "Termistor NTC (~2.0–3.0V a 25°C)", "Verificar esquema"),
                SensorPinSpec("Pin 5", "Masa IAT", "< 50 mV", "Verificar esquema")
            ),
            powerSupply = "12V (relé principal) o 5V", groundSpec = "Masa electrónica limpia", signalType = "Voltaje lineal o frecuencia",
            testProcedure = listOf(
                "Verificar flujo g/s con escáner: ralentí caliente ≈ 0.9–1.3 g/s por cada litro de motor.",
                "Medir alimentación y masa antes de cambiar el sensor.",
                "Limpiar únicamente con aerosol específico MAF Cleaner (nunca tocar el filamento)."
            ),
            toolsRequired = listOf("Destornillador Phillips o Torx seguridad", "Multímetro", "Spray MAF Cleaner"),
            removalSteps = listOf("Desconectar arnés", "Retirar 2 tornillos de sujeción", "Extraer recto sin golpear"),
            installationSteps = listOf("Verificar sello O-ring", "Apretar suave sin rajar plástico", "Reiniciar valores adaptativos si aplica"),
            oemReferenceNote = "Sensores MAF genéricos baratos suelen alterar curvas de mezcla y causar P0171/P0172.",
            alternativeBrands = listOf("Denso", "Hitachi", "Bosch", "Pierburg"),
            compatibilityNote = "Sensible a filtros de aire húmedos/aceitados o fugas de vacío posteriores."
        ),
        SensorPartSpec(
            id = "map", name = "Sensor de Presión Absoluta del Múltiple (MAP)", shortCode = "MAP",
            category = "Sensores de Admisión",
            functionBeginner = "Mide la succión (vacío) o presión del turbo dentro del múltiple de admisión para saber qué tanto esfuerzo está haciendo el motor.",
            functionPro = "Transductor piezoeléctrico de 5V que entrega voltaje proporcional a kPa absolutos (~100 kPa llave en ON sin arrancar; 28–40 kPa en ralentí atmosférico).",
            typicalLocation = "Sobre el múltiple de admisión o conectado mediante manguera corta al pleno.",
            connectorType = "3 pines (4 pines si integra IAT: T-MAP)", pinCount = 3,
            pins = listOf(
                SensorPinSpec("Pin 1", "Referencia +5V", "4.90 – 5.10 V", "Común en bus 5V"),
                SensorPinSpec("Pin 2", "Señal MAP", "~3.8–4.5V llave ON (100 kPa) / ~1.0–1.5V ralentí", "Proporcional al vacío"),
                SensorPinSpec("Pin 3", "Masa de sensores", "< 50 mV", "Retorno ECU")
            ),
            powerSupply = "5.0 V regulados", groundSpec = "Masa ECU", signalType = "Analógica 0.5–4.5 V",
            testProcedure = listOf(
                "Llave ON motor apagado: el escáner debe leer presión barométrica local (~94–101 kPa al nivel del mar; ~92 kPa en San Salvador ~650 msnm).",
                "En ralentí estable debe caer a 28–40 kPa.",
                "Aplicar vacío manual con bomba Mityvac y observar caída suave de voltaje."
            ),
            toolsRequired = listOf("Multímetro", "Bomba de vacío manual", "Dado 8/10mm o Torx"),
            removalSteps = listOf("Desconectar arnés", "Retirar tornillo/grapa", "Revisar manguera si es externo"),
            installationSteps = listOf("Lubricar O-ring con silicona/aire limpio", "Fijar sin fugas de vacío"),
            oemReferenceNote = "En motores Turbo (T-MAP), soporta presiones >100 kPa (hasta 250–300 kPa).",
            alternativeBrands = listOf("Bosch", "Denso", "Delphi", "Continental"),
            compatibilityNote = "Un MAP en corto interno puede tumbar toda la línea de 5V y apagar el motor."
        ),
        SensorPartSpec(
            id = "tps", name = "Sensor de Posición del Acelerador (TPS / ETC)", shortCode = "TPS",
            category = "Aceleración y Aire",
            functionBeginner = "Informa cuánto estás pisando o abriendo la garganta de aire del motor.",
            functionPro = "Potenciómetro doble o sensor Hall dual (TPS1 + TPS2 inversos/proporcionales) en cuerpos electrónicos ETC para redundancia de seguridad.",
            typicalLocation = "Costado del cuerpo de aceleración.",
            connectorType = "3 pines (cable) o 6 pines (cuerpo electrónico integrado ETC)", pinCount = 6,
            pins = listOf(
                SensorPinSpec("Pines 1-2", "Motor DC Mariposa (solo ETC)", "Control PWM desde ECU", "Mayor calibre"),
                SensorPinSpec("Pin 3", "Referencia +5V", "5.0 V", "Bus sensores"),
                SensorPinSpec("Pin 4", "Masa sensores", "< 50 mV", "Retorno ECU"),
                SensorPinSpec("Pin 5", "Señal TPS1", "0.5–0.9V cerrada -> ~4.5V abierta", "Ascendente"),
                SensorPinSpec("Pin 6", "Señal TPS2 (Redundancia)", "Inversa o mitad de escala según marca", "Seguridad")
            ),
            powerSupply = "5.0 V", groundSpec = "Masa ECU", signalType = "Dual analógica / Hall sin contacto",
            testProcedure = listOf(
                "Con ignición ON (sin encender motor), pisar pedal lentamente observando señal TPS1 y TPS2 sin saltos ni caídas a 0V.",
                "Verificar que TPS1 + TPS2 mantengan relación coherente (ej. suma ~5V si son inversos)."
            ),
            toolsRequired = listOf("Multímetro / Osciloscopio", "Escáner para reaprendizaje de cuerpo electrónico"),
            removalSteps = listOf("En cuerpos ETC modernos el TPS viene sellado con el cuerpo completo (no desarmar tapa remachada salvo instrucción OEM)."),
            installationSteps = listOf("Si se limpia o cambia cuerpo ETC, ejecutar procedimiento de aprendizaje de ralentí."),
            oemReferenceNote = "Nunca forzar con los dedos la mariposa electrónica con la llave puesta.",
            alternativeBrands = listOf("Hitachi", "Bosch", "VDO/Continental", "Denso"),
            compatibilityNote = "Fallas de correlación TPS1/TPS2 (P2135) activan modo emergencia inmediato."
        ),
        SensorPartSpec(
            id = "ect", name = "Sensor de Temperatura del Refrigerante (ECT)", shortCode = "ECT",
            category = "Refrigeración e Inyección",
            functionBeginner = "Mide qué tan caliente está el agua/refrigerante del motor para ajustar la mezcla en frío y encender los abanicos del radiador.",
            functionPro = "Termistor NTC (Coeficiente Negativo de Temperatura): a mayor temperatura, menor resistencia y menor voltaje en el divisor de tensión de 5V.",
            typicalLocation = "Toma de agua en la culata o carcasa del termostato.",
            connectorType = "2 pines", pinCount = 2,
            pins = listOf(
                SensorPinSpec("Pin 1", "Señal / Pull-up 5V ECU", "~3.2V frío (25°C) -> ~0.5V caliente (90°C)", "Divisor resistivo"),
                SensorPinSpec("Pin 2", "Masa de sensores", "< 50 mV", "Retorno ECU")
            ),
            powerSupply = "5.0 V a través de resistencia interna ECU", groundSpec = "Masa ECU", signalType = "NTC analógica",
            testProcedure = listOf(
                "Comparar ECT vs IAT en escáner tras reposo nocturno: deben diferir < 3°C.",
                "Desconectado: medir resistencia en frío (~2–3 kΩ a 25°C) y en caliente (~200–350 Ω a 90°C).",
                "Si el conector marca 5.0V constantes conectado, circuito abierto o sensor abierto; si marca 0V, cable a tierra."
            ),
            toolsRequired = listOf("Dado profundo 19mm o 21mm", "Multímetro", "Termómetro IR"),
            removalSteps = listOf("Esperar motor totalmente FRÍO", "Liberar presión del tapón y volver a cerrar", "Desenroscar rápido y colocar nuevo con arandela"),
            installationSteps = listOf("Purgar aire del sistema y revisar fugas al llegar a 90°C"),
            oemReferenceNote = "Algunos modelos antiguos tienen un sensor para el reloj del tablero (1 pin) y otro para la ECU (2 pines).",
            alternativeBrands = listOf("Bosch", "Denso", "Facet", "Fae", "Standard"),
            compatibilityNote = "Un ECT marcando -40°C hace que el carro ahogue de gasolina en caliente o no encienda."
        ),
        SensorPartSpec(
            id = "iat", name = "Sensor de Temperatura del Aire de Admisión (IAT)", shortCode = "IAT",
            category = "Sensores de Admisión",
            functionBeginner = "Mide la temperatura del aire que entra al motor porque el aire frío es más denso que el aire caliente.",
            functionPro = "Termistor NTC ubicado en el ducto de filtro o integrado dentro del MAF / T-MAP.",
            typicalLocation = "Caja del filtro de aire, ducto de admisión o integrado en MAF/MAP.",
            connectorType = "2 pines (independiente) o pines compartidos en MAF/T-MAP", pinCount = 2,
            pins = listOf(
                SensorPinSpec("Pin 1", "Señal 5V Pull-up", "~2.0–3.2V a temperatura ambiente", "NTC"),
                SensorPinSpec("Pin 2", "Masa de sensores", "< 50 mV", "Retorno ECU")
            ),
            powerSupply = "5.0 V vía resistencia ECU", groundSpec = "Masa ECU", signalType = "NTC analógica",
            testProcedure = listOf("Comparar temperatura ambiente real vs lectura IAT en escáner con motor frío."),
            toolsRequired = listOf("Multímetro", "Escáner OBD2"),
            removalSteps = listOf("Desconectar arnés", "Retirar de goma o sustituir unidad integrada si comparte MAF"),
            installationSteps = listOf("Asegurar estanqueidad para evitar entrada de aire sin filtrar"),
            oemReferenceNote = "Código P0113 suele indicar conector desconectado o cable cortado (señal fija en 5V = -40°C).",
            alternativeBrands = listOf("Denso", "Bosch", "NTK"),
            compatibilityNote = "Comprobar siempre el conector antes de cambiar el sensor."
        ),
        SensorPartSpec(
            id = "o2_afr", name = "Sensores de Oxígeno (O2 Banda Estrecha) y AFR (Banda Ancha)", shortCode = "O2 / AFR",
            category = "Escape y Emisiones",
            functionBeginner = "Miden cuánto oxígeno sobra en el tubo de escape para que la computadora sepa si está gastando de más o quemando muy seco.",
            functionPro = "O2 Zirconio (B1S2/B1S1 antiguo) genera 0.1–0.9V; Sensor AFR Planar/Wideband (B1S1 moderno) mide relación aire-combustible linealmente vía corriente de bombeo (Ip).",
            typicalLocation = "Múltiple de escape (Sensor 1 pre-catalizador) y después del catalizador (Sensor 2).",
            connectorType = "4 pines (O2 convencional) o 4/5/6 pines (AFR Banda Ancha)", pinCount = 4,
            pins = listOf(
                SensorPinSpec("Pines Calefactor (x2)", "Alimentación +12V y Control PWM ECU", "Resistencia calefactor típica: 3–15 Ω en frío", "Mismo color usualmente"),
                SensorPinSpec("Pin Señal (+)", "Señal O2 / Nernst", "O2: oscila 0.1–0.9V | AFR: ~2.2–3.3V según fabricante", "No confundir O2 con AFR"),
                SensorPinSpec("Pin Masa / Bombeo (-)", "Retorno señal", "< 50 mV (O2) / Corriente Ip (AFR)", "Consultar diagrama")
            ),
            powerSupply = "12V para calefactor interno", groundSpec = "Masa de referencia ECU", signalType = "Voltaica 0.1–0.9V (O2) o Corriente controlada (AFR)",
            testProcedure = listOf(
                "Medir resistencia del calefactor (3–15 Ω; infinito = abierto = P0135/P0141).",
                "Verificar +12V en pin de calefactor con motor en marcha.",
                "Observar gráfica en escáner a 2,000 RPM caliente."
            ),
            toolsRequired = listOf("Dado ranurado especial 22mm (7/8\") para sensor O2", "Multímetro", "Escáner con gráficas"),
            removalSteps = listOf("Aplicar penetrante en frío/tibio", "Usar dado ranurado 22mm para no dañar el cable ni redondear el hexágono"),
            installationSteps = listOf("Usar antiadherente únicamente en la rosca (si no viene preaplicado) sin tocar la punta cerámica", "Conectar bien lejos del escape"),
            oemReferenceNote = "CRÍTICO: Nunca instalar un sensor O2 convencional donde lleva un sensor AFR de banda ancha.",
            alternativeBrands = listOf("Denso", "NGK / NTK", "Bosch"),
            compatibilityNote = "Evitar sensores universales de empalme manual en sensores AFR modernos."
        ),
        SensorPartSpec(
            id = "abs_wss", name = "Sensor de Velocidad de Rueda (ABS / WSS)", shortCode = "ABS",
            category = "Frenos y Seguridad",
            functionBeginner = "Cuenta qué tan rápido gira cada llanta para evitar que se bloqueen al frenar de emergencia.",
            functionPro = "Sensor pasivo inductivo (2 pines, señal AC senoidal) o sensor activo magneto-resistivo/Hall (2 pines, señal de corriente 7/14 mA).",
            typicalLocation = "En cada portamangueta o eje trasero apuntando al anillo dentado o rodamiento magnético.",
            connectorType = "2 pines sellado", pinCount = 2,
            pins = listOf(
                SensorPinSpec("Pin 1", "Alimentación / Señal (+)", "~11–12V (Activo) o señal AC (Pasivo)", "Arnés paso de rueda"),
                SensorPinSpec("Pin 2", "Retorno señal (-)", "Pulsos 7mA / 14mA (Activo) o masa", "Arnés paso de rueda")
            ),
            powerSupply = "12V módulo ABS (Activo) / Ninguna (Inductivo)", groundSpec = "Retorno al módulo ABS", signalType = "Pulsos proporcionales a velocidad",
            testProcedure = listOf(
                "Comparar las 4 ruedas en datos en vivo del escáner rodando a 10–20 km/h.",
                "Medir resistencia en pasivos (~800–2,000 Ω). NOTA: En sensores activos NO probar con ohmímetro directamente si se sospecha daño electrónico; medir voltaje de referencia con arnés conectado."
            ),
            toolsRequired = listOf("Torre de seguridad y gato", "Dado 10mm o llave Allen/Torx", "Multímetro", "Escáner ABS"),
            removalSteps = listOf("Calzar vehículo y asegurar sobre torre", "Retirar rueda", "Desconectar grapas de arnés y tornillo de sensor"),
            installationSteps = listOf("Limpiar óxido del alojamiento para que no varíe el entrehierro (air gap)", "Fijar clips del cable para que no roce con la llanta al girar"),
            oemReferenceNote = "Al cambiar rodamientos delanteros con banda magnética, verificar lado magnético con tarjeta detectora antes de prensar.",
            alternativeBrands = listOf("ATE", "Bosch", "Denso", "Delphi"),
            compatibilityNote = "Derecho e izquierdo suelen tener distinta curvatura de cable y soporte."
        ),
        SensorPartSpec(
            id = "knock", name = "Sensor de Detonación / Pistoneo (KS)", shortCode = "KS",
            category = "Sensores de Motor",
            functionBeginner = "Es como un micrófono pegado al motor que escucha si hay golpeteo de combustión (cascabeleo) para atrasar la chispa y proteger los pistones.",
            functionPro = "Sensor piezoeléctrico resonante (~5–15 kHz) de 1 o 2 pines conectado a cable apantallado.",
            typicalLocation = "Bloque motor debajo del múltiple de admisión o entre bancos en motores V6/V8.",
            connectorType = "1 o 2 pines (con blindaje)", pinCount = 2,
            pins = listOf(
                SensorPinSpec("Pin 1", "Señal Piezo (+)", "mV AC al golpear suave el bloque (o ~2.5V bias)", "Cable blindado"),
                SensorPinSpec("Pin 2", "Masa / Retorno", "Masa ECU", "Cable blindado")
            ),
            powerSupply = "Autogenerado piezoeléctrico (con voltaje de monitoreo ~2.5V–5V en sistemas modernos)", groundSpec = "Masa/Blindaje ECU", signalType = "Vibración AC en kHz",
            testProcedure = listOf(
                "Medir resistencia interna en tipos planos modernos (~560 kΩ en algunos diseños; consultar manual) o prueba de mV AC con osciloscopio.",
                "Verificar que no esté partido por corrosión ni flojo."
            ),
            toolsRequired = listOf("Torquímetro (CRÍTICO)", "Dado 12/14mm o 24mm", "Multímetro"),
            removalSteps = listOf("Desconectar arnés", "Desenroscar sensor o perno central"),
            installationSteps = listOf("Limpiar rosca del bloque y apretar EXACTAMENTE al torque OEM (típico 20 Nm / 15 lb-ft). Exceso de torque rompe el cristal piezoeléctrico."),
            oemReferenceNote = "Apretar 'al tanteo' altera la sensibilidad acústica y dispara P0325.",
            alternativeBrands = listOf("Denso", "Bosch", "NTK"),
            compatibilityNote = "Muchos códigos P0325 son causados por conectores tostados por calor debajo de la admisión."
        ),
        SensorPartSpec(
            id = "frp", name = "Sensor de Presión del Riel de Combustible (FRP)", shortCode = "FRP",
            category = "Inyección GDI y Diésel CRDI",
            functionBeginner = "Mide la altísima presión de combustible dentro del riel de inyectores en motores modernos GDI y Diésel.",
            functionPro = "Transductor de alta presión de 5V (hasta 200–2,200 bar según sistema GDI o Common Rail) vital para arranque y dosificación.",
            typicalLocation = "Enroscado en un extremo del riel de alta presión.",
            connectorType = "3 pines", pinCount = 3,
            pins = listOf(
                SensorPinSpec("Pin 1", "Referencia +5V", "5.0 V", "Bus sensores"),
                SensorPinSpec("Pin 2", "Señal Presión Riel", "~0.5V a 0 bar; ~1.0–1.5V en ralentí", "Consultar tabla bar/V"),
                SensorPinSpec("Pin 3", "Masa sensores", "< 50 mV", "Retorno ECU")
            ),
            powerSupply = "5.0 V", groundSpec = "Masa ECU", signalType = "Analógica lineal 0.5–4.5V",
            testProcedure = listOf(
                "Leer presión deseada vs real en escáner antes de aflojar NADA.",
                "Verificar 5V y masa con multímetro en el conector."
            ),
            toolsRequired = listOf("Escáner con datos en vivo", "Multímetro", "Llave de patas/cuervo si se reemplaza"),
            removalSteps = listOf("ALTA PRESIÓN: Esperar al menos 10 minutos tras apagar motor y confirmar 0–5 bar en escáner antes de aflojar."),
            installationSteps = listOf("Usar sello nuevo si aplica, apretar a torque y purgar con escáner sin fugas."),
            oemReferenceNote = "ADVERTENCIA MORTAL: Chorro de diésel Common Rail (>1,500 bar) penetra la piel causando necrosis grave.",
            alternativeBrands = listOf("Bosch", "Denso", "Delphi", "Continental"),
            compatibilityNote = "Nunca usar sensores genéricos en rieles Common Rail."
        ),
        SensorPartSpec(
            id = "eop", name = "Sensor / Interruptor de Presión de Aceite (EOP / OPS)", shortCode = "EOP",
            category = "Lubricación",
            functionBeginner = "Vigila que la bomba de aceite esté lubricando el motor. Si enciende la luz roja de aceite en marcha, apaga el motor de inmediato.",
            functionPro = "Interruptor NC/NO calibrado (ej. 4–8 PSI) o transductor lineal de 3 pines (0–100 PSI) usado por ECU y VVT.",
            typicalLocation = "Cerca de la base del filtro de aceite o parte posterior de la culata.",
            connectorType = "1 pin (switch) o 3 pines (transductor)", pinCount = 3,
            pins = listOf(
                SensorPinSpec("Pin 1", "5V (si es 3 pines)", "5.0 V", "O switch 12V tablero"),
                SensorPinSpec("Pin 2", "Señal presión", "Proporcional a PSI o conmutación a masa", "ECU/Tablero"),
                SensorPinSpec("Pin 3", "Masa", "< 50 mV", "Bloque o arnés")
            ),
            powerSupply = "5V (transductor) / 12V lámpara (switch)", groundSpec = "Rosca al bloque o Pin 3", signalType = "Switch o lineal",
            testProcedure = listOf(
                "CRÍTICO: Si se enciende testigo de baja presión, NUNCA asumir que es solo el sensor; retirar el sensor y medir presión REAL con manómetro mecánico antes de seguir rodando."
            ),
            toolsRequired = listOf("Manómetro mecánico de presión de aceite", "Dado largo 24mm/27mm", "Multímetro"),
            removalSteps = listOf("Motor frío/tibio, colocar bandeja bajo el filtro", "Desconectar ficha (revisar si tiene fuga de aceite dentro del conector)"),
            installationSteps = listOf("Si es de 1 pin y usa masa por rosca, NO cubrir toda la rosca con cinta teflón aislante; usar sellador específico en filetes superiores."),
            oemReferenceNote = "Fuga de aceite a través del conector puede viajar por capilaridad hasta dañar el arnés.",
            alternativeBrands = listOf("Denso", "Bosch", "Standard", "Fae"),
            compatibilityNote = "Comprobar presión real en caliente: mínimo típico 10–15 PSI en ralentí y 35–60 PSI a 2,500 RPM."
        ),
        SensorPartSpec(
            id = "cop_coil", name = "Bobina de Encendido Individual (COP)", shortCode = "COP",
            category = "Encendido",
            functionBeginner = "Transforma los 12 voltios de la batería en más de 25,000 voltios para producir la chispa en la bujía.",
            functionPro = "Transformador inductivo con driver IGBT integrado (3/4 pines) o controlado directamente por driver ECU (2 pines).",
            typicalLocation = "Encima de cada bujía en la tapa de válvulas.",
            connectorType = "2, 3 o 4 pines (4 pines suele incluir señal de confirmación IGF Toyota/Lexus)", pinCount = 4,
            pins = listOf(
                SensorPinSpec("Pin 1", "+B Alimentación Ignición", "12.0 – 14.2 V con llave ON", "Fusible IGN/INJ"),
                SensorPinSpec("Pin 2", "IGT (Disparo desde ECU)", "Pulso 5V de 1.5–4.0 ms", "Individual por cilindro"),
                SensorPinSpec("Pin 3", "IGF (Confirmación, ej. Toyota)", "Pulso retorno a ECU", "Opcional según marca"),
                SensorPinSpec("Pin 4", "Masa", "< 100 mV bajo carga", "Culata/Bloque")
            ),
            powerSupply = "12V desde fusible IGN/COIL", groundSpec = "Masa de culata", signalType = "Pulso digital IGT 5V o conmutación primaria",
            testProcedure = listOf(
                "Prueba de intercambio: mover bobina del cilindro sospechoso a otro cilindro y verificar si el código P030x cambia de número.",
                "Medir +12V y masa en el conector antes de reemplazar."
            ),
            toolsRequired = listOf("Dado 10mm", "Multímetro", "Lámpara lógica o osciloscopio"),
            removalSteps = listOf("Desconectar ficha", "Retirar tornillo 10mm", "Extraer hacia arriba inspeccionando aceite en el pozo de bujía"),
            installationSteps = listOf("Si hay aceite en el pozo, cambiar empaque de tapa de válvulas antes de poner bobina nueva."),
            oemReferenceNote = "Bujías muy abiertas queman bobinas nuevas en semanas.",
            alternativeBrands = listOf("Denso", "NGK", "Bosch", "Hitachi", "Delphi"),
            compatibilityNote = "Usar siempre bujías con resistencia (R) para evitar interferencias electromagnéticas en la ECU."
        ),
        SensorPartSpec(
            id = "alternator", name = "Alternador y Regulador Inteligente", shortCode = "ALT",
            category = "Sistema de Carga",
            functionBeginner = "Genera la electricidad mientras el motor gira para alimentar el vehículo y mantener cargada la batería.",
            functionPro = "Generador trifásico con puente rectificador de diodos y regulador interno controlado por ECU vía PWM/LIN/BSS.",
            typicalLocation = "Lateral frontal del motor accionado por correa de accesorios.",
            connectorType = "Borne B+ grueso + conector regulador 1 a 4 pines (IG, L, S, LIN/COM)", pinCount = 4,
            pins = listOf(
                SensorPinSpec("Borne B+", "Salida de carga hacia batería", "13.8 – 14.6 V DC", "Cable rojo grueso con fusible 100-150A"),
                SensorPinSpec("Pin LIN / COM / RLO", "Control inteligente ECU", "Señal digital o PWM", "Sistemas modernos"),
                SensorPinSpec("Pin IG / S", "Ignición / Sensado batería", "12V llave ON / Batería directa", "Excitación"),
                SensorPinSpec("Carcasa", "Masa física", "< 0.2 V caída a borne (-)", "Bloque motor")
            ),
            powerSupply = "Excitación 12V + rotación mecánica", groundSpec = "Carcasa al bloque", signalType = "DC rectificada (rizado AC < 0.1 V)",
            testProcedure = listOf(
                "Medir voltaje con luces altas y A/C encendidos a 1,500 RPM (13.6–14.5 V; nota: en alternadores inteligentes puede variar 12.6–14.8 V según demanda).",
                "Medir rizado AC en bornes con multímetro en VAC (debe ser < 0.10–0.20 VAC; mayor indica diodo en corto).",
                "Medir caída de voltaje en cable B+ y en carcasa a negativo."
            ),
            toolsRequired = listOf("Multímetro", "Pinza amperimétrica DC", "Llave/barra para tensor de correa"),
            removalSteps = listOf("OBLIGATORIO: Desconectar borne NEGATIVO de batería primero para no hacer corto en B+.", "Destensar correa", "Desconectar cables y pernos"),
            installationSteps = listOf("Verificar polea clutch (OAD) si aplica", "Apretar B+ firme sin girar el perno interno", "Probar carga y rizado"),
            oemReferenceNote = "En vehículos modernos LIN/BSS, un alternador incorrecto deja encendido el testigo de batería aunque cargue 14V.",
            alternativeBrands = listOf("Denso", "Bosch", "Valeo", "Mitsubishi Electric"),
            compatibilityNote = "Nunca desconectar la batería con el motor encendido para 'probar' el alternador."
        )
    )

    val multimeterGuides: List<MultimeterTestGuide> = listOf(
        MultimeterTestGuide("mm_vdc", "1. Medición de Voltaje DC (Batería y Alimentaciones)", "Básico", "V⎓ (DC 20V)",
            "Punta ROJA al punto positivo o cable de alimentación (+12V / +5V).",
            "Punta NEGRA al borne negativo de batería o masa limpia del chasis.",
            "Batería reposo: 12.4–12.7 V | Carga: 13.8–14.5 V | Ref. sensores: 5.0 V",
            listOf("Girar perilla a V⎓ (DC).", "Colocar punta negra en borne negativo (-).", "Tocar con punta roja el borne positivo (+) o pin de alimentación.", "Leer valor en pantalla sin provocar cortocircuito entre pines vecinos."),
            "No toques simultáneamente dos pines adyacentes con una punta gruesa; usa alfiler backprobe.",
            "12.64", "V DC", true),
        MultimeterTestGuide("mm_ohm", "2. Medición de Resistencia (Ω)", "Básico", "Ω (Ohmios)",
            "Punta ROJA a un extremo del componente DESCONECTADO.",
            "Punta NEGRA al otro extremo del componente DESCONECTADO.",
            "Bobina inyector: 11–16 Ω | Calefactor O2: 3–15 Ω | Bus CAN: ~60 Ω",
            listOf("APAGAR ignición y DESCONECTAR el componente o batería.", "Seleccionar Ω en el multímetro.", "Juntar ambas puntas primero para verificar que marquen ~0.1–0.3 Ω.", "Medir el componente aislado."),
            "PELIGRO: Nunca midas resistencia (Ω) ni continuidad en un circuito con voltaje activo; dañas el multímetro o alteras la ECU.",
            "12.4", "Ω", true),
        MultimeterTestGuide("mm_cont", "3. Prueba de Continuidad", "Básico", "))) (Continuidad / Buzzer)",
            "Punta ROJA en un extremo del cable o fusible sin energía.",
            "Punta NEGRA en el otro extremo del mismo cable o fusible.",
            "Pitido continuo y < 0.5 Ω (OL = cable roto/abierto)",
            listOf("Asegurar circuito sin energía.", "Seleccionar símbolo de sonido/onda.", "Probar un cable de punta a punta.", "Mover suavemente el arnés buscando cortes intermitentes."),
            "Un cable con un solo hilo sano pitará en continuidad aunque no soporte amperaje; para cables de potencia usa Caída de Voltaje.",
            "0.2", "Ω ♪", true),
        MultimeterTestGuide("mm_vdrop", "4. Caída de Voltaje (Voltage Drop)", "Profesional", "V⎓ (escala mV o 2V)",
            "Punta ROJA en el extremo más cercano al positivo de batería (o en componente bajo carga).",
            "Punta NEGRA en el extremo más cercano al consumidor (o negativo de batería para tierras).",
            "Ideal: < 0.10 V (100 mV) en tierras y sensores | < 0.30 V en cables de carga/arranque",
            listOf("El circuito DEBE estar encendido y funcionando bajo carga real.", "Conectar en paralelo sobre el tramo de cable o masa a evaluar.", "Activar el consumidor (luces, arranque, electroventilador).", "Si marca >0.5V, ese tramo tiene resistencia/óxido."),
            "La caída de voltaje detecta cables sulfatados por dentro que engañan a la prueba de continuidad.",
            "0.04", "V (40mV)", true),
        MultimeterTestGuide("mm_amp", "5. Medición de Corriente (Amperios)", "Intermedio", "10A DC (Mover cable rojo a toma 10A)",
            "Punta ROJA en terminal positivo del circuito abierto.",
            "Punta NEGRA hacia el consumidor (el multímetro queda EN SERIE).",
            "Consumo típico bomba gasolina: 4–8 A | Consumo reposo: < 0.05 A (50 mA)",
            listOf("Mover cable rojo al conector 10A del multímetro.", "Abrir el circuito (nunca medir en paralelo como voltaje).", "Leer amperaje sin superar el límite de 10A del instrumento."),
            "PELIGRO DE CORTOCIRCUITO: Jamás toques ambos bornes de la batería con el multímetro en modo Amperios (10A); quema el fusible interno o explota puntas. Al terminar, regresa el cable rojo a V/Ω inmediatamente.",
            "5.42", "A DC", true),
        MultimeterTestGuide("mm_diode", "6. Prueba de Diodos (Alternador / Supresores)", "Intermedio", "►| (Diodo)",
            "Punta ROJA al ánodo (polarización directa) y luego invertir.",
            "Punta NEGRA al cátodo.",
            "Directa: 0.45–0.70 V | Inversa: OL (circuito abierto)",
            listOf("Componente totalmente desconectado.", "Seleccionar función Diodo.", "Probar en ambos sentidos: debe conducir solo en una dirección."),
            "Si marca 0.00V en ambos sentidos el diodo está en corto; si marca OL en ambos está abierto.",
            "0.56", "V (Dir)", true),
        MultimeterTestGuide("mm_fuse", "7. Prueba de Fusibles Sin Desmontarlos", "Básico", "V⎓ (DC 20V)",
            "Punta ROJA en el punto metálico izquierdo superior del fusible (y luego derecho).",
            "Punta NEGRA a masa buena del chasis o borne negativo.",
            "Ambos puntos = 12.6 V (Fusible sano) | Uno 12.6V y otro 0V (Fusible quemado)",
            listOf("Identificar puntos metálicos expuestos en el lomo del fusible.", "Con ignición en posición requerida, medir voltaje en ambos lados.", "No necesitas sacar el fusible evitando borrar memorias."),
            "Si ambos lados marcan 0V, ese circuito no tiene alimentación previa o la llave debe estar en ON.",
            "12.58", "V (OK)", true),
        MultimeterTestGuide("mm_relay", "8. Prueba de Relés de 4 y 5 Pines", "Intermedio", "Ω y V⎓",
            "Punta ROJA en pin 85 / 30 según paso.",
            "Punta NEGRA en pin 86 / 87.",
            "Bobina (85-86): 60–110 Ω | Contacto (30-87): OL en reposo, <0.5Ω energizado",
            listOf("Medir resistencia de bobina entre pines 85 y 86 (60–110 Ω).", "Medir entre 30 y 87 (debe ser OL; entre 30 y 87a en 5 pines debe ser <0.5Ω).", "Energizar 85(+)/86(-) con 12V protegidos y confirmar cierre 30-87 <0.5Ω."),
            "Algunos relés traen diodo interno en 85(+)/86(-): respetar polaridad al probar en banco.",
            "78.5", "Ω Bobina", true),
        MultimeterTestGuide("mm_ground", "9. Prueba de Tierras / Masas de Motor y Chasis", "Básico", "V⎓ (escala mV)",
            "Punta ROJA en carcasa del alternador, culata o pin de masa del sensor.",
            "Punta NEGRA directamente en el poste NEGATIVO de la batería.",
            "< 50 mV (0.05 V) en sensores | < 150 mV en bloque motor con luces/AC encendidos",
            listOf("Encender motor y cargas eléctricas (luces, desempañador).", "Medir diferencia de voltaje entre negativo de batería y masa a probar.", "Si supera 0.2V, limpiar o reemplazar trenza de masa."),
            "Una masa flotante hace que múltiples sensores marquen voltajes erróneos a la vez.",
            "0.03", "V (30mV)", true),
        MultimeterTestGuide("mm_power", "10. Prueba de Alimentaciones (+B y IG+)", "Básico", "V⎓",
            "Punta ROJA en pin +B o IG+ del arnés.",
            "Punta NEGRA en masa verificada.",
            "Igual al voltaje de batería (±0.2 V)",
            listOf("Comprobar con llave OFF (+B constante) y llave ON (IG+ conmutado).", "Si marca 12V con multímetro pero cae a 0V al conectar foco de prueba pequeño de 12V, el cable está parcialmente cortado."),
            "No uses focos incandescentes grandes en cables delgados de señal ECU.",
            "12.45", "V IG+", true),
        MultimeterTestGuide("mm_5v", "11. Verificación de Referencia de 5 Voltios", "Intermedio", "V⎓",
            "Punta ROJA en pin de alimentación VREF de MAP/TPS/APP/FRP.",
            "Punta NEGRA en pin de masa de sensores (o negativo batería).",
            "4.85 – 5.15 V DC estables",
            listOf("Poner ignición en ON sin arrancar.", "Medir el pin VREF.", "Si marca <4.5V o 0V, desconectar sensores que comparten el bus uno por uno hasta que regrese a 5.0V."),
            "Un solo sensor en corto puede bloquear el arranque completo del motor al tumbar la referencia de 5V.",
            "5.01", "V REF", true),
        MultimeterTestGuide("mm_open", "12. Detección de Circuitos Abiertos", "Intermedio", "V⎓ o Ω",
            "Punta ROJA en salida de alimentación o extremo de cable.",
            "Punta NEGRA a masa (prueba voltaje) o al otro extremo (resistencia desconectado).",
            "Voltaje presente al inicio y 0V después de la ruptura / OL en resistencia",
            listOf("Seguir el diagrama dividiendo el circuito por la mitad (conector intermedio).", "Si hay 12V/5V en un lado y 0V después, el corte está en ese tramo."),
            "Nunca pinches cables perforando el aislante sin sellar después con barniz o cinta vulcanizada; entra humedad y pudre el cobre.",
            "0.00", "V (Abierto)", false),
        MultimeterTestGuide("mm_short", "13. Detección de Cortocircuitos a Tierra o Positivo", "Profesional", "Ω / Foco de prueba en lugar de fusible",
            "Punta ROJA al cable sospechoso (conector desconectado en ambos extremos).",
            "Punta NEGRA a masa del chasis (para corto a tierra).",
            "Circuito sano aislado debe marcar OL (infinito) respecto a masa",
            listOf("Desconectar batería, módulo y carga del circuito.", "Medir Ω entre el cable y masa: si marca <5 Ω hay corto a tierra.", "Si quema fusibles al instante, colocar un foco de freno 12V en lugar del fusible para limitar corriente y mover arneses hasta que el foco se apague."),
            "Nunca pongas un fusible de mayor amperaje ni alambre puenteando un fusible que se quema.",
            "0.4", "Ω (CORTO!)", false),
        MultimeterTestGuide("mm_parasitic", "14. Prueba de Consumo Parasitario (Descarga Nocturna)", "Profesional", "mA / 10A en serie o mV sobre fusibles",
            "Punta ROJA al cable negativo desconectado.",
            "Punta NEGRA al poste negativo de la batería.",
            "< 50 mA (0.050 A) tras 30–45 minutos con puertas cerradas y llave lejos",
            listOf("Simular cierre de chapa de cofre/puertas.", "Conectar amperímetro en serie con negativo de batería sin abrir el circuito bruscamente.", "Esperar 30–45 min a que módulos entren en reposo.", "Si supera 50 mA, medir caída de mV en cada fusible usando tabla de conversión sin sacar fusibles."),
            "NO abrir puertas ni dar arranque con el multímetro en serie; el pico de corriente quema el fusible del multímetro.",
            "0.028", "A (28mA)", true),
        MultimeterTestGuide("mm_bat_alt", "15. Prueba Completa de Batería y Alternador", "Básico", "V⎓ + VAC (Rizado)",
            "Punta ROJA en poste positivo (+).",
            "Punta NEGRA en poste negativo (-).",
            "Reposo: 12.6V | Arranque: >9.6V | Carga: 13.8–14.5V | Rizado AC: <0.10 VAC",
            listOf("1. Medir en reposo (si acaba de rodar, encender luces altas 30 seg y apagar para quitar carga superficial).", "2. Medir mínimo durante arranque.", "3. Medir carga a 1,500 RPM con A/C y luces encendidas.", "4. Cambiar a VAC (AC) para comprobar que el rizado de diodos sea <0.10 V."),
            "Baterías liberan gas hidrógeno inflamable: cero chispas o cigarrillos cerca.",
            "14.22", "V Carga", true)
    )

    val oscilloscopeWaveforms: List<OscilloscopeWaveformSpec> = listOf(
        OscilloscopeWaveformSpec(
            id = "osc_ckp_ind", title = "CKP Inductivo (36-2 Dientes)", targetComponent = "Sensor Cigüeñal VR",
            timebase = "5 ms/div", voltageScale = "5 V/div (AC acoplado o DC)", triggerSetup = "Flanco ascendente +1.0 V",
            normalSignature = "Onda senoidal simétrica positiva/negativa cuya amplitud aumenta con las RPM, con hueco amplio de sincronía (2 dientes faltantes).",
            faultIndicators = "Picos desiguales (rueda doblada), amplitud <0.5V en arranque (entrehierro grande) o interrupciones en caliente.",
            waveformPoints = List(60) { i ->
                val cycle = i % 30
                if (cycle in 26..28) 0f else sin(cycle * PI.toFloat() * 0.75f) * (if (cycle == 29) 1.35f else 1.0f)
            }
        ),
        OscilloscopeWaveformSpec(
            id = "osc_ckp_hall", title = "CKP / CMP Efecto Hall (0–5V)", targetComponent = "Sensores Digitales Hall",
            timebase = "10 ms/div", voltageScale = "2 V/div", triggerSetup = "Flanco ascendente +2.5 V",
            normalSignature = "Onda cuadrada limpia con base en 0.0–0.2V y techo constante en 4.9–5.0V, flancos verticales rápidos.",
            faultIndicators = "Techo caído (<4.0V), base levantada (>0.8V por mala masa) o pulsos perdidos al calentar.",
            waveformPoints = List(60) { i ->
                when {
                    i in 24..28 -> 0f
                    (i / 4) % 2 == 0 -> 1f
                    else -> 0f
                }
            }
        ),
        OscilloscopeWaveformSpec(
            id = "osc_cop", title = "Bobina de Encendido (Primario / Trigger IGT)", targetComponent = "Bobina COP",
            timebase = "2 ms/div", voltageScale = "5 V/div (IGT) / 100 V/div (Primario)", triggerSetup = "Flanco descendente o pico",
            normalSignature = "Pulso de carga (dwell) de ~2.0–3.5 ms seguido de pico inductivo limpio y oscilación de descarga de bobina.",
            faultIndicators = "Ausencia de oscilaciones residuales al final de la chispa indica bobina en corto entre espiras.",
            waveformPoints = List(60) { i ->
                when {
                    i in 10..22 -> 0.8f
                    i == 23 -> 1.4f
                    i in 24..29 -> 0.35f + (if (i % 2 == 0) 0.1f else -0.1f)
                    i in 30..33 -> sin((i - 30) * 1.6f) * 0.25f
                    else -> 0f
                }
            }
        ),
        OscilloscopeWaveformSpec(
            id = "osc_inj", title = "Inyector de Combustible (Saturado MPI)", targetComponent = "Inyector Gasolina",
            timebase = "2 ms/div", voltageScale = "20 V/div", triggerSetup = "Flanco ascendente +25 V",
            normalSignature = "Nivel 12V -> caída a 0V durante pulso (2.5–4.0 ms) -> pico inductivo de 50–70V al cerrar -> joroba de cierre de aguja (pintle hump).",
            faultIndicators = "Pico inductivo muy bajo (<30V) indica espiras en corto; sin joroba indica aguja atascada.",
            waveformPoints = List(60) { i ->
                when {
                    i < 12 -> 0.25f
                    i in 12..25 -> 0.0f
                    i == 26 -> 1.35f
                    i == 27 -> 0.75f
                    i in 28..30 -> 0.35f
                    else -> 0.25f
                }
            }
        ),
        OscilloscopeWaveformSpec(
            id = "osc_maf", title = "Sensor MAF (Aceleración rápida / Snap Throttle)", targetComponent = "Sensor MAF Analógico",
            timebase = "200 ms/div", voltageScale = "1 V/div", triggerSetup = "Flanco ascendente +1.8 V",
            normalSignature = "~1.0V en ralentí, subida instantánea >3.8–4.2V al acelerar a fondo sin ruido eléctrico.",
            faultIndicators = "Techo perezoso (<3.2V al acelerar) indica MAF contaminado o filtro restringido.",
            waveformPoints = List(60) { i ->
                when {
                    i < 15 -> 0.22f
                    i in 15..22 -> 0.22f + (i - 15) * 0.1f
                    i in 23..30 -> 0.92f - (i - 23) * 0.08f
                    else -> 0.28f
                }
            }
        ),
        OscilloscopeWaveformSpec(
            id = "osc_can", title = "Red CAN Bus Alta Velocidad (CAN-H / CAN-L)", targetComponent = "Red CAN 500 kbps",
            timebase = "20 µs/div", voltageScale = "1 V/div", triggerSetup = "Flanco +2.8 V en CAN-H",
            normalSignature = "Señales espejo diferenciales: CAN-H sube de 2.5V a 3.5V mientras CAN-L baja simétricamente de 2.5V a 1.5V.",
            faultIndicators = "Señal redondeada, asimétrica, pegada a 0V/12V o sin imagen espejo indica corto o falta de terminación 120 Ω.",
            waveformPoints = List(60) { i ->
                val bit = (i / 3) % 3
                if (bit == 0) 0.5f else if (i % 2 == 0) 0.85f else 0.15f
            }
        ),
        OscilloscopeWaveformSpec(
            id = "osc_lin", title = "Red LIN Bus (Alternador / Carrocería)", targetComponent = "Red LIN 1-Wire",
            timebase = "500 µs/div", voltageScale = "5 V/div", triggerSetup = "Flanco descendente +8 V",
            normalSignature = "Bus de 1 cable que descansa en ~12V (recesivo) y conmuta limpiamente hasta ~1V (dominante).",
            faultIndicators = "Señal fija en 12V o caída a 0V constante impide comunicación con alternador/módulos de puerta.",
            waveformPoints = List(60) { i ->
                if (i in 8..16 || (i in 20..50 && i % 4 < 2)) 0.1f else 0.95f
            }
        ),
        OscilloscopeWaveformSpec(
            id = "osc_o2", title = "Sensor de Oxígeno B1S1 (Banda Estrecha)", targetComponent = "Sonda Lambda Zirconio",
            timebase = "500 ms/div", voltageScale = "0.2 V/div", triggerSetup = "Flanco +0.45 V",
            normalSignature = "Cicla suavemente entre 0.15V (pobre) y 0.85V (rica) al menos 1–2 veces por segundo a 2,000 RPM.",
            faultIndicators = "Línea plana o transición lenta (>300 ms de pobre a rico) indica sensor lento o contaminado.",
            waveformPoints = List(60) { i ->
                0.5f + 0.42f * sin(i * 0.42f)
            }
        )
    )

    val wiringCircuits: List<WiringCircuitSpec> = listOf(
        WiringCircuitSpec(
            id = "wire_ecu_power", title = "Alimentación ECU / Relé Principal EFI", category = "Motor y ECU",
            documentedLevel = "Arquitectura estándar multipunto (verificar número de pin exacto en manual OEM del VIN)",
            nodes = listOf(
                WiringNode("bat", "Batería 12V (+)", "BATTERY", 0.12f, 0.25f, "Poste +"),
                WiringNode("fus_main", "Fusible AM2/EFI (20-30A)", "FUSE", 0.36f, 0.25f, "Caja motor"),
                WiringNode("rel_efi", "Relé Principal EFI (30->87)", "RELAY", 0.62f, 0.25f, "Controlado por IGSW / ECU MREL"),
                WiringNode("ecu", "ECU / ECM (+B / IGP)", "ECU", 0.86f, 0.45f, "Pines +B / +BM"),
                WiringNode("gnd", "Masas E1 / E01 (Culata)", "GROUND", 0.50f, 0.80f, "Tornillo masa motor")
            ),
            edges = listOf(
                WiringEdge("bat", "fus_main", "+B Permanente", "Cable grueso hacia caja fusibles", "12.6 V"),
                WiringEdge("fus_main", "rel_efi", "Alimentación Pin 30 Relé", "Verificar color en tapa fusibles", "12.6 V"),
                WiringEdge("rel_efi", "ecu", "Salida Pin 87 -> ECU +B", "Alimentación inyectores/bobinas/ECU", "12.6–14.2 V"),
                WiringEdge("ecu", "gnd", "Retorno Masa Potencia", "Caída máx. permitida <0.1V", "0.00–0.08 V")
            ),
            diagnosticTip = "Si el Check Engine NO enciende al poner llave en ON, revisa en orden: Fusible EFI -> Relé Principal -> Pin +B de ECU -> Masa E1."
        ),
        WiringCircuitSpec(
            id = "wire_5v_bus", title = "Bus Compartido de Referencia 5V (MAP / TPS / APP)", category = "Sensores",
            documentedLevel = "Topología estándar 5V regulada (consultar pinout específico del vehículo)",
            nodes = listOf(
                WiringNode("ecu_5v", "Regulador 5V ECU (VC)", "ECU", 0.15f, 0.45f, "Salida 5.0V"),
                WiringNode("node_splice", "Empalme VREF", "FUSE", 0.42f, 0.45f, "Nodo arnés motor"),
                WiringNode("map", "Sensor MAP", "SENSOR", 0.78f, 0.20f, "Pin Vcc / Señal / Masa"),
                WiringNode("tps", "Sensor TPS / ETC", "SENSOR", 0.78f, 0.50f, "Pin Vcc / TPS1-2 / Masa"),
                WiringNode("gnd_s", "Retorno Masa Sensores (E2)", "GROUND", 0.42f, 0.82f, "Masa limpia ECU")
            ),
            edges = listOf(
                WiringEdge("ecu_5v", "node_splice", "Línea VREF 5.0V", "Protegida internamente", "5.00 V ±0.15V"),
                WiringEdge("node_splice", "map", "Alimentación MAP", "Desconectar si cae <4.5V", "5.00 V"),
                WiringEdge("node_splice", "tps", "Alimentación TPS", "Desconectar si cae <4.5V", "5.00 V"),
                WiringEdge("map", "gnd_s", "Masa limpia compartida", "No unir a masa chasis", "<0.05 V"),
                WiringEdge("tps", "gnd_s", "Masa limpia compartida", "Retorno hacia pin E2 ECU", "<0.05 V")
            ),
            diagnosticTip = "Si un sensor en la línea 5V entra en cortocircuito, todos los sensores del mismo bus caen a 0V y el motor puede apagarse."
        ),
        WiringCircuitSpec(
            id = "wire_start_charge", title = "Circuito de Arranque y Alternador", category = "Arranque y Carga",
            documentedLevel = "Circuito clásico de potencia y mando (documentado)",
            nodes = listOf(
                WiringNode("bat2", "Batería 12V", "BATTERY", 0.14f, 0.30f, "Poste + y -"),
                WiringNode("igsw", "Switch Ignición / Botón", "FUSE", 0.40f, 0.20f, "Posición START"),
                WiringNode("pnp", "Inhibidor P/N o Clutch", "RELAY", 0.64f, 0.20f, "Bloqueo seguridad"),
                WiringNode("rel_st", "Relé de Arranque", "RELAY", 0.84f, 0.35f, "Pin 87 -> Terminal S"),
                WiringNode("starter", "Motor de Arranque", "SENSOR", 0.55f, 0.68f, "Cable grueso + Terminal S"),
                WiringNode("alt", "Alternador B+", "ECU", 0.20f, 0.72f, "Fusible ALT 120A")
            ),
            edges = listOf(
                WiringEdge("bat2", "starter", "Cable directo calibre grueso", "Sin fusible en muchos modelos", "12.6V / >9.6V crank"),
                WiringEdge("bat2", "igsw", "Alimentación AM1", "Fusible principal", "12.6 V"),
                WiringEdge("igsw", "pnp", "Señal START", "Solo activa en P/N o clutch pisado", "12.0 V al dar arranque"),
                WiringEdge("pnp", "rel_st", "Excitación bobina relé", "Habilita terminal S", "12.0 V"),
                WiringEdge("rel_st", "starter", "Mando Solenoide (Pin S)", "Empuja Bendix", "12.0 V en arranque"),
                WiringEdge("alt", "bat2", "Carga trifásica rectificada", "Vía Fusible ALT 100-150A", "13.8–14.5 V")
            ),
            diagnosticTip = "Si solo hace un clic y no gira: medir voltaje directo en Terminal S mientras alguien da arranque."
        ),
        WiringCircuitSpec(
            id = "wire_can_bus", title = "Red CAN Bus (OBD2 Pines 6 y 14)", category = "Redes CAN y LIN",
            documentedLevel = "Estándar ISO 15765-4 / J1962 (Pines OBD2 verificados)",
            nodes = listOf(
                WiringNode("dlc", "Conector OBD2 (DLC)", "FUSE", 0.15f, 0.45f, "Pin 6 CAN-H | Pin 14 CAN-L"),
                WiringNode("ecm", "ECM / Motor (Term 120Ω)", "ECU", 0.45f, 0.22f, "Resistencia terminal 120 Ω"),
                WiringNode("abs", "Módulo ABS / VSC", "SENSOR", 0.50f, 0.72f, "Nodo intermedio"),
                WiringNode("tcm", "TCM Transmisión", "SENSOR", 0.82f, 0.28f, "Par trenzado CAN"),
                WiringNode("bcm", "BCM / Tablero (Term 120Ω)", "ECU", 0.82f, 0.68f, "Resistencia terminal 120 Ω")
            ),
            edges = listOf(
                WiringEdge("dlc", "ecm", "Bus CAN-H / CAN-L", "Par trenzado (evitar destrenzar)", "2.6V / 2.4V"),
                WiringEdge("dlc", "abs", "Derivación CAN", "Medición total = 60 Ω (sin batería)", "60 Ω"),
                WiringEdge("ecm", "tcm", "Tramas RPM / Torque", "500 kbps", "Diferencial 2V"),
                WiringEdge("abs", "bcm", "Velocidad rueda / Seguridad", "500 kbps", "Diferencial 2V")
            ),
            diagnosticTip = "Con batería desconectada: 60 Ω = bus sano; 120 Ω = línea abierta o una resistencia perdida; <40 Ω = corto entre CAN-H y CAN-L."
        ),
        WiringCircuitSpec(
            id = "wire_ac_fan", title = "Electroventiladores y Aire Acondicionado", category = "Refrigeración y A/C",
            documentedLevel = "Lógica estándar controlada por ECU/BCM",
            nodes = listOf(
                WiringNode("bat_ac", "Batería / Fusible FAN", "BATTERY", 0.15f, 0.25f, "30A–40A"),
                WiringNode("ect_s", "Sensor ECT + Presión A/C", "SENSOR", 0.22f, 0.72f, "Señales hacia ECU"),
                WiringNode("ecu_ac", "ECU Motor", "ECU", 0.52f, 0.50f, "Activa masas de relés"),
                WiringNode("rel_fan", "Relés FAN1 / FAN2 / Clutch A/C", "RELAY", 0.78f, 0.28f, "Caja relés"),
                WiringNode("fan_m", "Motores Ventilador / Compresor", "GROUND", 0.82f, 0.75f, "Masa chasis")
            ),
            edges = listOf(
                WiringEdge("bat_ac", "rel_fan", "Potencia 12V", "Fusible alto amperaje", "12.6 V"),
                WiringEdge("ect_s", "ecu_ac", "Solicitud térmica (>96°C)", "O presión A/C activa", "Analógica 0.5–4.5V"),
                WiringEdge("ecu_ac", "rel_fan", "Control de bobina relé", "Cierra masa o +12V", "Comando ECU"),
                WiringEdge("rel_fan", "fan_m", "Salida hacia abanicos", "Probar giro sin ruidos ni consumo excesivo", "12.6–14V")
            ),
            diagnosticTip = "Si el A/C no enfría en tráfico, confirma si ambos abanicos arrancan al encender el botón A/C."
        ),
        WiringCircuitSpec(
            id = "wire_srs_abs", title = "Sistema ABS y Advertencia SRS Airbag", category = "Seguridad Activa y Pasiva",
            documentedLevel = "Protocolo de seguridad estricto",
            nodes = listOf(
                WiringNode("bat_s", "Fusibles ABS / SRS", "FUSE", 0.18f, 0.30f, "Alimentación IGN"),
                WiringNode("wss", "Sensores Rueda WSS (x4)", "SENSOR", 0.22f, 0.72f, "2 pines por rueda"),
                WiringNode("abs_m", "Módulo HECU ABS", "ECU", 0.55f, 0.50f, "Válvulas + Bomba"),
                WiringNode("srs_m", "Módulo SRS (Restringido)", "GROUND", 0.85f, 0.50f, "Conectores AMARILLOS")
            ),
            edges = listOf(
                WiringEdge("bat_s", "abs_m", "Alimentación Bomba y Solenoides", "Fusibles 30A/40A", "12.6 V"),
                WiringEdge("wss", "abs_m", "Señal de 4 ruedas", "Comparar velocidades en vivo", "Pulsos / AC"),
                WiringEdge("abs_m", "srs_m", "Red CAN compartida", "No puentear ni medir resistencia en detonadores SRS", "CAN Bus")
            ),
            diagnosticTip = "NUNCA midas continuidad ni resistencia con multímetro en conectores amarillos de Airbag/Pretensores: la corriente del multímetro puede detonar el airbag.",
            safetyWarning = "PELIGRO SRS AIRBAG: Esperar 10 minutos tras desconectar batería negativa antes de tocar conectores amarillos."
        )
    )

    val explodedSystems: List<ExplodedSystemSpec> = listOf(
        ExplodedSystemSpec(
            id = "exp_engine", title = "Motor DOHC, Distribución, Pistones y Culata",
            subtitle = "Toca cada número sobre el diagrama para inspeccionar piezas, síntomas y montaje",
            callouts = listOf(
                ExplodedPartCallout(1, "Árboles de levas y VVT", 0.48f, 0.22f, "REF-CAM-DOHC",
                    "Abren y cierran válvulas de admisión y escape en sincronía con el cigüeñal.",
                    "Ruido de traqueteo en arranque en frío (piñón VVT) o códigos P0011/P0016.",
                    listOf("Trabar árboles en punto muerto superior (PMS).", "Medir desgaste de lóbulos y holgura de válvulas.", "Aplicar aceite de montaje al reinstalar tapas en secuencia OEM."),
                    "Llaves 10/12mm + Torquímetro Nm"),
                ExplodedPartCallout(2, "Cadena / Correa de Distribución y Tensores", 0.16f, 0.42f, "REF-TIMING-KIT",
                    "Sincroniza cigüeñal y árboles de levas en relación exacta 2:1.",
                    "Cadena estirada causa P0016/P0017 y ruido metálico; correa rota dobla válvulas en motores de interferencia.",
                    listOf("Alinear marcas de tiempo antes de desarmar.", "Cambiar kit completo: cadena/correa + tensor + guías + bomba de agua si es movida por distribución.", "Dar 2 vueltas completas a mano al cigüeñal tras instalar para verificar que no trabe."),
                    "Kit de traba de levas + Torquímetro"),
                ExplodedPartCallout(3, "Culata, Válvulas y Empaque", 0.56f, 0.35f, "REF-HEAD-GASKET",
                    "Sella la cámara de combustión y separa conductos de aceite y refrigerante.",
                    "Sobrecalentamiento, mezcla de agua con aceite ('café con leche'), burbujas en radiador o pérdida de compresión entre cilindros.",
                    listOf("Medir planitud de culata con regla rectificada y galgas.", "Usar pernos de culata nuevos si son tipo TTY (torque + ángulo).", "Apretar en espiral del centro hacia afuera en pasadas progresivas."),
                    "Dado Torx/Rib + Goniómetro angular"),
                ExplodedPartCallout(4, "Pistones, Anillos y Bielas", 0.42f, 0.56f, "REF-PISTON-RING",
                    "Comprimen la mezcla y transmiten la fuerza de combustión al cigüeñal.",
                    "Humo azul en escape (consumo de aceite), baja compresión y soplado excesivo en cárter (blow-by).",
                    listOf("Medir luz entre puntas de anillos dentro del cilindro.", "Escalonar aberturas de anillos a 120° según manual.", "Verificar holgura de metales con Plastigauge."),
                    "Compresor de anillos + Micrómetro"),
                ExplodedPartCallout(5, "Cigüeñal y Rueda Fónica (CKP)", 0.44f, 0.76f, "REF-CRANK-SHAFT",
                    "Convierte movimiento lineal de pistones en rotación hacia la transmisión.",
                    "Golpe grave al acelerar (biela/bancada) o pérdida de señal CKP por diente dañado.",
                    listOf("Verificar juego axial y radial con micrómetro/Plastigauge.", "Apretar polea damper al torque exacto (suele requerir llave retenedora)."),
                    "Dado impacto 19/22mm + Torquímetro alto rango"),
                ExplodedPartCallout(6, "Múltiple de Admisión e Inyectores", 0.78f, 0.32f, "REF-INTAKE-INJ",
                    "Distribuye aire filtrado hacia cada cilindro e inyecta combustible atomizado.",
                    "Fugas de vacío (P0171), silbidos o fallos de cilindro por O-rings resecos.",
                    listOf("Reemplazar sellos de múltiple y O-rings de inyectores al desmontar.", "Apretar progresivamente para no deformar múltiple plástico."),
                    "Dados 10/12mm + Limpiador de admisión")
            )
        ),
        ExplodedSystemSpec(
            id = "exp_brakes_susp", title = "Frenos, Suspensión y Dirección",
            subtitle = "Componentes críticos de seguridad de chasis",
            callouts = listOf(
                ExplodedPartCallout(1, "Caliper, Pastillas y Disco de Freno", 0.25f, 0.40f, "REF-BRAKE-FRONT",
                    "Convierte presión hidráulica en fricción para detener la rueda.",
                    "Chirrido agudo, vibración en pedal al frenar (disco alabeado) o jalón hacia un lado.",
                    listOf("Asegurar vehículo en torres.", "Lubricar pines deslizantes con grasa siliconada de alta temperatura (nunca grasa común).", "Comprimir pistón abriendo purgador o vigilando nivel de depósito DOT 4."),
                    "Dado 14/17mm + Prensa de pistón + Torquímetro"),
                ExplodedPartCallout(2, "Amortiguador y Resorte Helicoidal (McPherson)", 0.50f, 0.25f, "REF-STRUT-MAC",
                    "Absorbe irregularidades y mantiene la llanta pegada al asfalto.",
                    "Fuga de aceite en el vástago, rebote excesivo o golpe seco superior (base/balero).",
                    listOf("ADVERTENCIA: Usar prensor de resortes certificado antes de aflojar tuerca central del vástago."),
                    "Prensor de espirales + Llaves 17/19mm"),
                ExplodedPartCallout(3, "Rótula, Tijera y Bujes", 0.52f, 0.68f, "REF-CTRL-ARM",
                    "Articula la suspensión permitiendo giro y recorrido vertical.",
                    "Clac metálico en baches, desgaste irregular de llantas y juego en la rueda al palanquear.",
                    listOf("Comprobar holgura con rueda en el aire.", "Apretar bujes de goma con la suspensión cargada a altura de manejo para no retorcerlos."),
                    "Extractor de rótulas + Alineación posterior"),
                ExplodedPartCallout(4, "Cremallera y Terminales de Dirección", 0.78f, 0.52f, "REF-STEERING-RACK",
                    "Transmite el giro del volante a las ruedas delanteras (hidráulica o EPS eléctrica).",
                    "Juego muerto en volante, guardapolvos rotos o testigo EPS encendido.",
                    listOf("Contar vueltas exactas al sacar terminal externo y enviar a alineación inmediata tras reparar."),
                    "Extractor terminales + Llave 19/21mm")
            )
        ),
        ExplodedSystemSpec(
            id = "exp_trans_cool", title = "Transmisión, Diferencial, Refrigeración y Combustible",
            subtitle = "Sistemas de potencia, tracción y control térmico",
            callouts = listOf(
                ExplodedPartCallout(1, "Transmisión Automática / CVT / Manual", 0.25f, 0.48f, "REF-TRANS-UNIT",
                    "Multiplica el par del motor según velocidad y carga.",
                    "Patina al acelerar, golpes en cambios, zumbido de baleros CVT o fugas en retenes.",
                    listOf("Identificar código de caja y fluido exacto (WS, HCF-2, SP-IV, Mercon LV/ULV, GL-4).", "Cambiar filtro interno/externo y ajustar nivel por temperatura."),
                    "Escáner con lectura TFT + Bomba de llenado"),
                ExplodedPartCallout(2, "Diferencial / Eje Propulsor", 0.72f, 0.68f, "REF-DIFF-AXLE",
                    "Reparte torque entre ruedas permitiendo velocidades distintas en curva.",
                    "Zumbido continuo a 60–90 km/h o fuga de valvulina por retén de piñón.",
                    listOf("Aflojar SIEMPRE el tapón de llenado antes que el de drenaje.", "Usar aceite GL-5 (o LS para autoblocante) según especificación."),
                    "Cuadrante 3/8\" o Allen 10mm + Aceite GL-5"),
                ExplodedPartCallout(3, "Bomba de Agua, Termostato y Radiador", 0.35f, 0.22f, "REF-COOLING-SYS",
                    "Mantiene el motor en su ventana térmica ideal (85°C–98°C).",
                    "Sobrecalentamiento, fuga verde/rosa por orificio testigo de bomba o P0128.",
                    listOf("Trabajar solo en frío.", "Usar refrigerante OAT/HOAT del color y norma correcta (nunca agua de grifo)."),
                    "Probador de presión de radiador + Embudo de purga"),
                ExplodedPartCallout(4, "Bomba de Combustible, Filtro y Riel", 0.75f, 0.25f, "REF-FUEL-SYS",
                    "Suministra combustible limpio y a presión constante hacia los inyectores.",
                    "Pérdida de fuerza en subidas, arranque largo o P0171 bajo carga.",
                    listOf("Aliviar presión antes de desconectar acoples rápidos.", "Verificar corriente de bomba y manómetro antes de cambiar."),
                    "Manómetro de combustible + Desconectores rápidos")
            )
        )
    )

    val toolsCatalog: List<ToolGuideItem> = listOf(
        ToolGuideItem("t_wrenches", "Llaves Combinadas (Fija y Corona)", "Herramienta Manual",
            "Métricas esenciales: 8, 10, 12, 13, 14, 15, 17, 19 mm (SAE: 5/16\" a 3/4\")",
            "Aflojar tuercas donde no cabe un dado; la parte de corona (cerrada) agarra 6 lados sin barrer la tuerca.",
            "Usa siempre primero el lado cerrado (corona) para aflojar; deja la boca abierta solo para girar rápido o tuberías.",
            "Nunca golpees una llave común con martillo ni uses otro tubo para palanca excesiva."),
        ToolGuideItem("t_sockets", "Juego de Dados (6 Puntas y 12 Puntas)", "Herramienta Manual",
            "Cuadrante 1/4\" (4–14mm), 3/8\" (8–19mm) y 1/2\" (14–32mm)",
            "Casi el 90% de tornillos del motor, frenos y suspensión.",
            "Para tornillos duros u oxidados usa dados de 6 puntas (hexagonales): agarran las caras planas y no redondean esquinas.",
            "No uses dados cromados delgados en pistola de impacto; usa dados negros de impacto Cr-Mo."),
        ToolGuideItem("t_ratchet", "Matracas (Ratchets) y Extensiones", "Herramienta Manual",
            "1/4\", 3/8\" y 1/2\" + extensiones 3\", 6\", 10\" + nudo universal",
            "Girar tornillos rápido en espacios reducidos sin sacar el dado.",
            "La matraca es para girar rápido, NO para romper tornillos ultra apretados (para eso usa maneral de fuerza / breaker bar).",
            "Asegura que el dado entre hasta el fondo del tornillo antes de hacer fuerza."),
        ToolGuideItem("t_torque", "Torquímetro (Llave Dinamométrica)", "Precisión",
            "Pequeño 5–25 Nm (tapa válvulas/sensores) y Grande 20–210 Nm (ruedas/culata)",
            "Apretar bujías, tuercas de rueda, sensores knock, culata y suspensión al valor exacto del fabricante.",
            "Ajusta el valor en la escala, aprieta suave y detente exactamente al escuchar el primer 'clic'.",
            "Al guardar un torquímetro de clic, regrésalo siempre al valor mínimo de escala para no vencer el resorte interno."),
        ToolGuideItem("t_screw_pliers", "Destornilladores, Torx y Pinzas", "Herramienta Manual",
            "Phillips #1/#2, Plano, Torx T15–T45, Pinza punta, corte y presión",
            "Abrazaderas, sensores MAF (Torx), seguros de conectores y clips plásticos.",
            "Usa pinza extractora de grapas para plásticos en vez de destornillador plano para no quebrar molduras.",
            "Nunca uses un destornillador como cincel ni palanca cerca de cables con corriente."),
        ToolGuideItem("t_pullers", "Extractores (Rótulas, Poleas y Filtros)", "Especializada",
            "Extractor de filtro de aceite (cinta/arana/taza), extractor de rótulas y de 2/3 patas",
            "Sacar filtros apretados, rótulas cónicas y poleas sin dañar ejes.",
            "Para filtros de cartucho plástico (ej. Toyota 2ZR) usa llave de taza exacta de 64mm 14 flautas.",
            "Los extractores a rosca deben ir centrados y lubricados; nunca mires de frente un extractor bajo alta tensión."),
        ToolGuideItem("t_jacks", "Gato Hidráulico, Calzas y Torres de Seguridad", "Elevación",
            "Gato caimán 2–3 Toneladas + Par de torres (burros) 3 Toneladas + Calzas de rueda",
            "Levantar y sostener el vehículo de forma segura para frenos, aceite o suspensión.",
            "1. Freno de mano y calzas en llantas que quedan en el suelo. 2. Levantar con el gato en punto reforzado. 3. Bajar el peso sobre las TORRES antes de meter manos o cuerpo.",
            "PROHIBIDO METERSE DEBAJO DE UN CARRO SOSTENIDO SOLO POR EL GATO HIDRÁULICO. Los sellos hidráulicos fallan sin aviso."),
        ToolGuideItem("t_instruments", "Multímetro, Escáner OBD2 y Osciloscopio", "Diagnóstico",
            "Multímetro True-RMS 10MΩ, Escáner OBD2 Bluetooth/USB, Osciloscopio 2+ canales",
            "Comprobar sensores, voltajes, códigos de falla y señales en tiempo real antes de cambiar piezas.",
            "Empieza dominando voltaje DC, caída de voltaje y lectura de códigos antes de pasar al osciloscopio.",
            "Nunca uses lámpara de prueba de foco grande en líneas de ECU; usa multímetro o punta lógica LED.")
    )
}
