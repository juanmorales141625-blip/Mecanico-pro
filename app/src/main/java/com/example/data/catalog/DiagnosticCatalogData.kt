package com.example.data.catalog

import com.example.data.model.Obd2CodeSpec
import com.example.data.model.SymptomTree

object DiagnosticCatalogData {

    val obd2Codes: List<Obd2CodeSpec> = listOf(
        Obd2CodeSpec(
            code = "P0300",
            system = "Encendido / Combustión",
            title = "Fallo de encendido múltiple / aleatorio detectado",
            beginnerMeaning = "Uno o más cilindros del motor no están quemando bien la mezcla de gasolina y aire. Esto hace que el motor tiemble y pierda fuerza.",
            proMeaning = "Múltiples eventos de fallo de encendido (misfire) que exceden el umbral de variación de velocidad angular del cigüeñal (CKP) medido por la ECU.",
            severity = "ALTA (Si la luz Check Engine parpadea, detén el motor para no dañar el catalizador)",
            possibleCauses = listOf(
                "Bujías desgastadas, con electrodo abierto o contaminadas con aceite",
                "Bobinas de encendido defectuosas o botas de goma agrietadas con fuga de chispa",
                "Fuga de vacío en mangueras de admisión o empaque del múltiple",
                "Baja presión de combustible o inyectores sucios",
                "Baja compresión mecánica o sincronización fuera de punto"
            ),
            relatedSensors = listOf("CKP (Cigüeñal)", "CMP (Árbol de levas)", "MAF / MAP", "O2 / AFR"),
            suspectParts = listOf("Bujías", "Bobinas COP", "Inyectores", "Mangueras de vacío", "Bomba de combustible"),
            componentLocation = "Parte superior de la culata (bujías/bobinas) y riel de admisión.",
            wiringPathSummary = "ECU -> Pin de disparo IGT hacia cada bobina COP -> Alimentación 12V desde relé principal IG+ -> Masa en bloque/culata.",
            confirmationTests = listOf(
                "1. Leer congelamiento de cuadro (Freeze Frame) y contadores de misfire por cilindro.",
                "2. Inspeccionar bujías visualmente y verificar calibración sin cambiar por suposición.",
                "3. Intercambiar bobina del cilindro con falla hacia otro cilindro y verificar si el código se mueve (ej. P0301 -> P0302).",
                "4. Medir alimentación 12V y tierra en conector de bobina con multímetro o lámpara lógica.",
                "5. Verificar presión de combustible y fugas de vacío con humo o lectura STFT/LTFT."
            ),
            technicalValues = "Alimentación bobina: 12.0–14.4 V | Pulsos IGT: 5V o 12V onda cuadrada (osciloscopio) | Compresión típica gasolina: 140–185 PSI (variación <10% entre cilindros).",
            repairProcedure = listOf(
                "Confirmar si la falla es de chispa, combustible, aire o compresión antes de comprar piezas.",
                "Reemplazar únicamente el componente comprobado como defectuoso (o juego de bujías si cumplen intervalo).",
                "Aplicar grasa dieléctrica en la punta de goma de la bobina y apretar bujías con torquímetro.",
                "Borrar código OBD2 y verificar contadores de misfire en prueba de manejo."
            ),
            compatibleParts = listOf("Bujías Iridio NGK/Denso según código de motor", "Bobinas Denso/Hitachi/Bosch", "Limpiador dieléctrico")
        ),
        Obd2CodeSpec(
            code = "P0171",
            system = "Mezcla Aire-Combustible (Banco 1)",
            title = "Sistema demasiado pobre (Lean) - Banco 1",
            beginnerMeaning = "Está entrando demasiado aire sin medir o llegando poca gasolina al motor. El motor puede sentirse débil o temblar en semáforos.",
            proMeaning = "Los ajustes de combustible a corto y largo plazo (STFT + LTFT) en Banco 1 superan el umbral positivo (+20% a +25%) para compensar mezcla pobre detectada por el sensor O2/AFR.",
            severity = "MEDIA (No ignorar: mezcla pobre eleva temperatura en cámara y válvulas)",
            possibleCauses = listOf(
                "Manguera de admisión agrietada después del sensor MAF o fuga de vacío (PCV, booster)",
                "Sensor MAF sucio o descalibrado reportando menos gramos/seg de aire real",
                "Baja presión de bomba de combustible o filtro obstruido",
                "Inyectores parcialmente tapados",
                "Fuga de escape antes del sensor de oxígeno primario (O2 B1S1)"
            ),
            relatedSensors = listOf("MAF", "MAP", "AFR / O2 B1S1"),
            suspectParts = listOf("Manguera de admisión", "Válvula PCV", "Sensor MAF", "Bomba/filtro de combustible"),
            componentLocation = "Conducto entre caja del filtro de aire y cuerpo de aceleración; línea de vacío y riel de combustible.",
            wiringPathSummary = "Sensor MAF (5V/12V, Masa, Señal) -> ECU | Sensor AFR/O2 B1S1 -> ECU.",
            confirmationTests = listOf(
                "1. Observar LTFT en ralentí vs a 2,500 RPM con escáner: si baja a 2,500 RPM, es fuga de vacío; si empeora bajo carga, es falta de combustible o MAF.",
                "2. Revisar visualmente fuelles de goma entre filtro de aire y mariposa y manguera PCV.",
                "3. Realizar prueba de humo en admisión (nunca rociar aerosoles inflamables sobre motor caliente).",
                "4. Medir presión de riel de combustible con manómetro."
            ),
            technicalValues = "STFT + LTFT normal: -8% a +8% | MAF ralentí motor 1.8L-2.0L caliente: ~1.8 a 2.8 g/s | Presión combustible MPI típica: 40–60 PSI.",
            repairProcedure = listOf(
                "Reparar fugas de vacío o reemplazar manguera PCV/admisión agrietada.",
                "Si el MAF marca bajo y está contaminado, limpiar únicamente con spray MAF Cleaner específico (no limpia carburadores).",
                "Verificar caída de LTFT hacia 0% tras la reparación."
            ),
            compatibleParts = listOf("Limpiador MAF CRC/Liqui Moly", "Manguera admisión OEM", "Válvula PCV")
        ),
        Obd2CodeSpec(
            code = "P0335",
            system = "Sensores de Posición / Sincronización",
            title = "Mal funcionamiento del circuito del sensor CKP (Cigüeñal)",
            beginnerMeaning = "La computadora del motor no está recibiendo la señal que indica si el cigüeñal gira. Por eso el motor puede tardar mucho en encender o apagarse de golpe.",
            proMeaning = "Ausencia o pérdida de coherencia de señal del sensor de posición del cigüeñal (CKP) durante el arranque o funcionamiento.",
            severity = "ALTA (Puede impedir el arranque o apagar el vehículo en circulación)",
            possibleCauses = listOf(
                "Sensor CKP dañado internamente (bobina abierta o elemento Hall fallando en caliente)",
                "Cableado rozado cerca del escape/polea o conector con aceite/sulfatación",
                "Rueda fónica / reluctor dañado, sucio con limadura metálica o holgura excesiva",
                "Falla en alimentación de 5V/12V o masa desde la ECU"
            ),
            relatedSensors = listOf("CKP", "CMP"),
            suspectParts = listOf("Sensor CKP", "Conector de arnés CKP", "Rueda reluctora"),
            componentLocation = "Parte baja del bloque motor, junto a la polea del cigüeñal o campana de transmisión.",
            wiringPathSummary = "ECU (Ref 5V o Pull-up / Señal / Masa sensor) <-> Conector CKP de 2 o 3 pines.",
            confirmationTests = listOf(
                "1. Verificar en escáner si marca RPM durante el arranque (si marca 0 RPM, revisar circuito CKP).",
                "2. Si es inductivo (2 pines): medir resistencia con multímetro (típico 400–2,500 Ω según modelo) y voltaje AC al dar arranque.",
                "3. Si es Hall (3 pines): medir alimentación (5V o 12V), masa (<50 mV) y pulso en cable de señal con osciloscopio.",
                "4. Inspeccionar pines del conector y continuidad hasta la ECU."
            ),
            technicalValues = "Hall: Vcc 5.0V o 12V, señal cuadrada 0–5V | Inductivo: resistencia 400–2,500 Ω y >0.5 VAC en arranque.",
            repairProcedure = listOf(
                "Limpiar conector y verificar que no haya aceite filtrándose por el retén.",
                "Confirmar señal ausente en el sensor antes de reemplazarlo.",
                "Instalar sensor OEM o equivalente de marca (Denso/Bosch/Hitachi) respetando torque y O-ring nuevo."
            ),
            compatibleParts = listOf("Sensor CKP Denso / Bosch / Hitachi / OEM")
        ),
        Obd2CodeSpec(
            code = "P0420",
            system = "Control de Emisiones / Catalizador",
            title = "Eficiencia del sistema catalizador por debajo del umbral (Banco 1)",
            beginnerMeaning = "El convertidor catalítico ya no está limpiando los gases de escape como debería, aunque muchas veces el problema empieza por fugas de escape o fallas de mezcla previas.",
            proMeaning = "La ECU detecta que la oscilación del sensor O2 trasero (B1S2) sigue de cerca al sensor delantero (B1S1), indicando baja capacidad de almacenamiento de oxígeno del catalizador.",
            severity = "BAJA/MEDIA (No detiene el vehículo, pero aumenta emisiones y puede indicar tapamiento)",
            possibleCauses = listOf(
                "Convertidor catalítico degradado por antigüedad, misfire previo o consumo de aceite",
                "Fuga en el tubo de escape entre B1S1 y B1S2 entrando aire externo",
                "Sensor O2 trasero (B1S2) lento o contaminado",
                "Falla previa de mezcla rica/pobre (P0171/P0172/P0300)"
            ),
            relatedSensors = listOf("O2 B1S1 (Delantero)", "O2 B1S2 (Trasero)"),
            suspectParts = listOf("Empaque de escape", "Sensor O2 B1S2", "Convertidor catalítico"),
            componentLocation = "Debajo del vehículo o múltiple de escape integrado (manifold-cat).",
            wiringPathSummary = "O2 B1S2 (4 cables: Calefactor +12V, Control Calefactor ECU, Señal O2, Masa sensor).",
            confirmationTests = listOf(
                "1. Resolver primero cualquier código de misfire (P030x) o mezcla (P017x).",
                "2. Graficar en escáner B1S1 vs B1S2 con motor a temperatura normal y 2,000 RPM constantes: B1S2 debe mantenerse estable (~0.6–0.75 V); si oscila igual que B1S1, el catalizador perdió eficiencia.",
                "3. Revisar fugas de escape y medir contrapresión si hay pérdida de potencia."
            ),
            technicalValues = "B1S1 normal: oscila 0.1–0.9 V (o lambda ~1.0 en AFR) | B1S2 normal con catalizador sano: estable 0.60–0.75 V.",
            repairProcedure = listOf(
                "Reparar fugas de escape o falla de combustión antes de cambiar el catalizador.",
                "Si el catalizador está fundido o colapsado, instalar repuesto homologado (nunca vaciarlo ni anular sensores).",
                "Verificar monitores OBD2 tras ciclo de manejo."
            ),
            compatibleParts = listOf("Empaque múltiple/escape", "Sensor O2 Denso/NTK", "Catalizador homologado"),
            safetyWarning = "El sistema de escape alcanza >400°C. Trabajar únicamente en frío y sobre torres de seguridad."
        ),
        Obd2CodeSpec(
            code = "P0128",
            system = "Refrigeración del Motor",
            title = "Temperatura del refrigerante por debajo de la temperatura de regulación del termostato",
            beginnerMeaning = "El motor tarda demasiado en llegar a su temperatura normal de trabajo, generalmente porque el termostato se quedó abierto.",
            proMeaning = "El sensor ECT no alcanza el umbral mínimo esperado dentro del tiempo calculado según flujo de aire/carga desde el arranque en frío.",
            severity = "MEDIA (Aumenta el consumo de combustible y desgaste del motor)",
            possibleCauses = listOf(
                "Termostato atascado abierto o con sello de goma dañado",
                "Sensor ECT descalibrado reportando temperatura menor a la real",
                "Nivel bajo de refrigerante o ventilador eléctrico encendido permanentemente"
            ),
            relatedSensors = listOf("ECT (Temperatura de refrigerante)", "IAT"),
            suspectParts = listOf("Termostato", "Sensor ECT", "Refrigerante"),
            componentLocation = "Salida de culata o toma de agua del radiador.",
            wiringPathSummary = "ECU (Ref 5V vía resistencia pull-up -> Señal ECT / Masa de sensores).",
            confirmationTests = listOf(
                "1. Comparar temperatura ECT vs IAT en frío antes de arrancar (deben coincidir ±2°C).",
                "2. Encender motor en frío y tocar la manguera superior/inferior del termostato: si se entibia inmediatamente antes de 75°C, el termostato está abierto.",
                "3. Verificar lectura ECT vs termómetro infrarrojo en carcasa del termostato."
            ),
            technicalValues = "Temperatura normal de operación: 85°C–98°C | ECT en frío (25°C): ~2.0–2.5 kΩ (~3.0 V).",
            repairProcedure = listOf(
                "Dejar enfriar el motor completamente antes de abrir el sistema.",
                "Reemplazar termostato y empaque/O-ring, rellenar con refrigerante especificado y purgar aire del circuito.",
                "Confirmar apertura del termostato y encendido correcto de electroventiladores."
            ),
            compatibleParts = listOf("Termostato OEM", "Refrigerante específico del fabricante"),
            safetyWarning = "PELIGRO DE QUEMADURAS: Nunca abrir el tapón del radiador o depósito con el motor caliente."
        ),
        Obd2CodeSpec(
            code = "P0101",
            system = "Admisión de Aire",
            title = "Problema de rango/rendimiento en circuito del sensor MAF",
            beginnerMeaning = "El sensor que mide cuánto aire entra al motor está enviando una lectura que no coincide con lo que el motor debería estar respirando.",
            proMeaning = "La señal de flujo másico de aire (MAF) diverge del modelo teórico calculado por la ECU mediante RPM, TPS y MAP.",
            severity = "MEDIA",
            possibleCauses = listOf(
                "Elemento sensor MAF sucio por polvo o aceite de filtros de alto flujo",
                "Fuga de aire después del MAF (abrazadera suelta o manguera rota)",
                "Filtro de aire muy obstruido o mal asentado",
                "Caída de voltaje o mala masa en el arnés del MAF"
            ),
            relatedSensors = listOf("MAF", "MAP", "TPS"),
            suspectParts = listOf("Sensor MAF", "Filtro de aire", "Ducto de admisión"),
            componentLocation = "Inmediatamente después de la caja del filtro de aire.",
            wiringPathSummary = "Conector 4/5 pines: +12V (o 5V), Masa potencia/sensor, Señal MAF, Señal IAT.",
            confirmationTests = listOf(
                "1. Revisar filtro de aire y ductos sin grietas.",
                "2. Medir alimentación (12V o 5V según vehículo) y masa en conector del MAF.",
                "3. Observar lectura g/s en ralentí y aceleración suave."
            ),
            technicalValues = "Ralentí caliente: aprox. 1.0 g/s por cada litro de cilindrada (ej. 2.0L ≈ 2.0–2.6 g/s).",
            repairProcedure = listOf(
                "Reemplazar filtro de aire obstruido y sellar fugas.",
                "Limpiar sensor con aerosol MAF Cleaner sin tocar el filamento/chip.",
                "Si persiste fuera de rango con alimentación correcta, reemplazar sensor MAF."
            ),
            compatibleParts = listOf("Sensor MAF Denso/Hitachi/Bosch", "Filtro de aire")
        ),
        Obd2CodeSpec(
            code = "P0562",
            system = "Carga / Sistema Eléctrico",
            title = "Voltaje del sistema bajo",
            beginnerMeaning = "La batería o el alternador no están manteniendo suficiente electricidad para el vehículo. Puede causar fallas en varios módulos a la vez.",
            proMeaning = "El voltaje de batería monitoreado por la ECU (+B / IG) cae por debajo del umbral mínimo (~10.5–11.5 V) con motor en marcha.",
            severity = "ALTA (Puede dejar el vehículo varado o apagar dirección asistida eléctrica)",
            possibleCauses = listOf(
                "Alternador no carga o regulador defectuoso",
                "Correa de accesorios floja o rota",
                "Bornes de batería sulfatados o cables de masa oxidados",
                "Batería dañada con celda en corto"
            ),
            relatedSensors = listOf("Sensor de corriente de batería", "Regulador de alternador"),
            suspectParts = listOf("Batería 12V", "Alternador", "Correa serpentina", "Terminales/masas"),
            componentLocation = "Compartimento de batería y parte frontal lateral del motor (alternador).",
            wiringPathSummary = "Alternador B+ -> Fusible principal (100A-150A) -> Positivo Batería | Masa chasis/motor <-> Negativo Batería.",
            confirmationTests = listOf(
                "1. Medir voltaje en bornes de batería motor apagado (esperado 12.4–12.7 V).",
                "2. Medir con motor encendido y luces/AC encendidos (esperado 13.6–14.5 V).",
                "3. Medir caída de voltaje entre borne B+ del alternador y positivo batería (<0.3 V), y entre carcasa del alternador y negativo batería (<0.2 V)."
            ),
            technicalValues = "Reposo: 12.6 V | Arranque mínimo: >9.6 V | Carga alternador: 13.8–14.5 V | Caída de voltaje máx.: 0.3 V.",
            repairProcedure = listOf(
                "Limpiar y apretar bornes y masas principales antes de condenar el alternador.",
                "Comprobar tensión de correa y fusible principal ALT.",
                "Reparar o reemplazar alternador/batería según prueba de carga."
            ),
            compatibleParts = listOf("Batería AGM/Estándar", "Alternador Denso/Bosch/Valeo", "Correa serpentina")
        ),
        Obd2CodeSpec(
            code = "P0700",
            system = "Transmisión Automática / CVT",
            title = "Solicitud de luz MIL por falla en el módulo de control de transmisión (TCM)",
            beginnerMeaning = "La computadora de la caja automática/CVT detectó un problema y pidió encender la luz del tablero. Se necesita leer los códigos internos de la transmisión.",
            proMeaning = "Código informativo de la ECU indicando que existe al menos un DTC activo en el módulo TCM. No señala la falla específica por sí solo.",
            severity = "MEDIA/ALTA",
            possibleCauses = listOf(
                "Falla en sensor de velocidad de entrada/salida (ISS/OSS)",
                "Solenoide de presión o cambios atascado / circuito abierto",
                "Nivel bajo o degradación severa del fluido ATF/CVT",
                "Conector de arnés de transmisión con humedad o aceite"
            ),
            relatedSensors = listOf("ISS", "OSS", "TFT (Temperatura ATF)", "TR (Rango de palanca)"),
            suspectParts = listOf("Fluido de transmisión específico", "Solenoides", "Sensores de velocidad", "Arnés TCM"),
            componentLocation = "Cuerpo de transmisión y módulo TCM.",
            wiringPathSummary = "TCM <-> Red CAN Bus (CAN-H/CAN-L) hacia ECU <-> Conectores externos de transmisión.",
            confirmationTests = listOf(
                "1. Escanear específicamente el módulo TCM (no solo motor genérico) para obtener el código P07xx/P27xx exacto.",
                "2. Verificar nivel, color y olor del fluido siguiendo el método térmico exacto del vehículo.",
                "3. Inspeccionar conector principal de la transmisión."
            ),
            technicalValues = "Resistencia típica de solenoides On/Off: 12–25 Ω | Solenoides lineales PWM: 3–6 Ω (verificar tabla del modelo).",
            repairProcedure = listOf(
                "Nunca cambiar la transmisión ni realizar 'lavado a presión' sin leer el código interno del TCM.",
                "Comprobar nivel de fluido y probar eléctricamente solenoides/sensores desde el conector del TCM."
            ),
            compatibleParts = listOf("Fluido ATF/CVT OEM exacto", "Filtro de transmisión", "Solenoide específico")
        ),
        Obd2CodeSpec(
            code = "U0100",
            system = "Red de Comunicación CAN Bus",
            title = "Pérdida de comunicación con el módulo ECM/PCM",
            beginnerMeaning = "Los módulos electrónicos del vehículo no logran 'hablar' con la computadora principal del motor. Suele deberse a falta de voltaje, masa o cableado CAN dañado.",
            proMeaning = "Timeout en tramas CAN de alta velocidad (500 kbps) provenientes del ECM/PCM detectado por ABS, TCM, BCM o Tablero.",
            severity = "ALTA (Puede impedir arranque y encender múltiples testigos ABS/Check/VSC)",
            possibleCauses = listOf(
                "Fusible quemado o relé principal ECM/EFI defectuoso",
                "Falta de masa o alimentación en el ECM",
                "Cortocircuito o circuito abierto en líneas CAN-H / CAN-L",
                "Otro módulo en la misma red bloqueando el bus CAN"
            ),
            relatedSensors = listOf("Red CAN-H (Pin 6 OBD2)", "Red CAN-L (Pin 14 OBD2)"),
            suspectParts = listOf("Relé principal EFI", "Fusibles ECM", "Cableado par trenzado CAN", "Módulo ECM"),
            componentLocation = "Caja de fusibles, conector OBD2 pines 6 y 14, y ramal principal hacia ECM.",
            wiringPathSummary = "Conector DLC Pin 6 (CAN-H) y Pin 14 (CAN-L) <-> Resistencias terminales 120 Ω <-> ECM / TCM / ABS.",
            confirmationTests = listOf(
                "1. Comprobar si el vehículo tiene Check Engine encendido al poner ignición ON (si no enciende, falta alimentación/masa al ECM).",
                "2. Con BATERÍA DESCONECTADA, medir resistencia entre Pin 6 y Pin 14 del conector OBD2 (esperado ~60 Ω).",
                "3. Con ignición ON, medir voltaje DC: CAN-H ≈ 2.6–3.5 V, CAN-L ≈ 1.5–2.4 V (suma ≈ 5.0 V)."
            ),
            technicalValues = "Resistencia Bus CAN sano (batería desconectada): 58–62 Ω | CAN-H: ~2.7V | CAN-L: ~2.3V.",
            repairProcedure = listOf(
                "Verificar primero fusibles, masas del ECM y voltaje de batería (>12.2V).",
                "Si la resistencia CAN es 120 Ω (circuito abierto) o <45 Ω (corto), aislar ramas por conector hasta localizar el tramo o módulo en corto."
            ),
            compatibleParts = listOf("Fusibles / Relé principal", "Reparación de par trenzado CAN")
        ),
        Obd2CodeSpec(
            code = "C0035",
            system = "Frenos ABS / Control de Tracción",
            title = "Falla en circuito de sensor de velocidad de rueda delantera izquierda",
            beginnerMeaning = "El sistema antibloqueo de frenos (ABS) no recibe la lectura de giro de la llanta delantera izquierda. Los frenos normales siguen funcionando, pero sin asistencia ABS.",
            proMeaning = "Señal ausente, abierta o en cortocircuito en el sensor WSS (Wheel Speed Sensor) delantero izquierdo hacia el módulo HECU/ABS.",
            severity = "MEDIA (Conducir con precaución: ABS y control de estabilidad desactivados)",
            possibleCauses = listOf(
                "Cable del sensor cortado o rozado contra la llanta/suspensión",
                "Sensor sucio con viruta metálica o golpeado",
                "Rodamiento de maza (balero) con anillo magnético dañado o instalado al revés",
                "Conector sulfatado"
            ),
            relatedSensors = listOf("Sensor WSS ABS"),
            suspectParts = listOf("Sensor ABS delantero izquierdo", "Arnés de rueda", "Rodamiento/anillo fónico"),
            componentLocation = "Portamangueta (knuckle) detrás del disco de freno delantero izquierdo.",
            wiringPathSummary = "Módulo ABS <-> Conector paso de rueda <-> Sensor WSS (2 pines: Magneto-resistivo activo o Inductivo).",
            confirmationTests = listOf(
                "1. Revisar visualmente el cable desde la rueda hasta el guardafango.",
                "2. Comparar datos en vivo de las 4 ruedas al rodar lentamente.",
                "3. Medir resistencia (si inductivo: ~800–2,000 Ω) o corriente/voltaje de referencia (si activo Hall/MR) comparando con la rueda derecha."
            ),
            technicalValues = "Sensor pasivo inductivo: 0.8–2.0 kΩ | Sensor activo: ~11–12V referencia y señal de 7 mA / 14 mA.",
            repairProcedure = listOf(
                "Desmontar y limpiar sensor y ventana del anillo reluctor.",
                "Reparar o sustituir sensor/arnés dañado respetando sus grapas de sujeción.",
                "Borrar DTC del módulo ABS y comprobar velocidad igual en las 4 ruedas."
            ),
            compatibleParts = listOf("Sensor ABS ATE/Bosch/Denso", "Clips de arnés")
        ),
        Obd2CodeSpec(
            code = "P0A80",
            system = "Híbridos (HV Battery)",
            title = "Reemplazar paquete de batería híbrida (desequilibrio de bloques)",
            beginnerMeaning = "El sistema híbrido detectó que uno o más bloques internos de la batería grande de alto voltaje ya no retienen carga igual que los demás.",
            proMeaning = "Diferencia de voltaje entre pares de bloques de la batería HV superior al umbral especificado bajo carga/descarga, o ventilador de enfriamiento HV obstruido.",
            severity = "ALTA / ALTA TENSIÓN (Requiere técnico capacitado en sistemas híbridos y EPP dieléctrico)",
            possibleCauses = listOf(
                "Degradación de celdas en uno o varios módulos NiMH/Li-Ion",
                "Ventilador de enfriamiento de batería HV obstruido con pelusa provocando sobrecalentamiento",
                "Barras colectoras (busbars) y pines de sensado sulfatados/corroídos"
            ),
            relatedSensors = listOf("Sensores de voltaje de bloque HV", "Sensores de temperatura de batería HV"),
            suspectParts = listOf("Batería HV", "Ducto/ventilador de enfriamiento HV", "Arnés de sensado de voltaje"),
            componentLocation = "Debajo del asiento trasero o piso del maletero.",
            wiringPathSummary = "Módulos HV -> Arnés naranja/sensores hacia ECU de Batería (Smart Unit).",
            confirmationTests = listOf(
                "1. Leer voltajes individuales de cada bloque (Block 1..N) en vivo bajo aceleración suave y frenado regenerativo.",
                "2. Verificar limpieza del filtro y funcionamiento del ventilador de enfriamiento HV.",
                "3. Nunca abrir la carcasa HV sin guantes dieléctricos Clase 0 (1,000V) probados y retiro del Service Plug."
            ),
            technicalValues = "Diferencia normal entre bloques HV bajo carga: <0.30 V | Falla típica: >1.0–1.2 V.",
            repairProcedure = listOf(
                "Limpiar primero ducto y ventilador de batería HV (mantenimiento preventivo).",
                "Derivar reparación de celdas HV a especialista certificado con equipo dieléctrico."
            ),
            compatibleParts = listOf("Filtro ventilador batería HV", "Paquete batería HV OEM/remanufacturado certificado"),
            safetyWarning = "PELIGRO MORTAL (200V–400V DC): No intervenir batería híbrida sin guantes dieléctricos 1000V, herramientas aisladas y protocolo LOTO."
        )
    )

    val symptomTrees: List<SymptomTree> = listOf(
        SymptomTree(
            id = "no_start",
            symptomTitle = "No enciende",
            iconHint = "power_off",
            clarifyingQuestions = listOf(
                "¿Al girar la llave o presionar el botón, el motor de arranque gira con fuerza, hace solo un 'clic', o no hace nada?",
                "¿Encienden las luces del tablero y la luz testigo del Check Engine en posición ON?",
                "¿Parpadea un testigo de llave/candado (inmovilizador)?"
            ),
            orderedChecks = listOf(
                "1. Medir voltaje de batería en reposo (>=12.4V) y durante el intento de arranque (>=9.6V).",
                "2. Si no gira: probar señal en terminal S del arranque, fusible STARTER/AM2, relé e interruptor P/N o clutch.",
                "3. Si gira pero no arranca: verificar 3 pilares SIN cambiar piezas: (a) RPM en escáner (CKP), (b) Chispa en bobina, (c) Presión de combustible o pulso de inyector.",
                "4. Revisar estado del inmovilizador si corta pulso de inyección/chispa tras 2 segundos."
            ),
            criticalRule = "Nunca reemplaces motor de arranque, bomba ni batería sin medir primero voltaje en reposo, caída de voltaje y señal de disparo."
        ),
        SymptomTree(
            id = "rough_idle",
            symptomTitle = "Tiembla / ralentí inestable",
            iconHint = "vibration",
            clarifyingQuestions = listOf(
                "¿Tiembla más en frío, en caliente o al poner D/R con el aire encendido?",
                "¿Está encendida o parpadeando la luz Check Engine?",
                "¿Se limpió recientemente el cuerpo de aceleración o se desconectó la batería?"
            ),
            orderedChecks = listOf(
                "1. Escanear DTCs y revisar contadores de misfire por cilindro y STFT/LTFT.",
                "2. Si no hay misfire eléctrico, inspeccionar soportes de motor/transmisión por vibración mecánica.",
                "3. Buscar fugas de vacío (mangueras PCV, servofreno, admisión) y revisar estado de bujías.",
                "4. Verificar limpieza de cuerpo de aceleración y aprendizaje de ralentí."
            ),
            criticalRule = "Si el temblor viene acompañado de luz Check parpadeando, hay fallo de combustión activo: no acelerar fuerte para proteger el catalizador."
        ),
        SymptomTree(
            id = "stalls",
            symptomTitle = "Se apaga en marcha",
            iconHint = "warning",
            clarifyingQuestions = listOf(
                "¿Se apaga al detenerse en semáforos o circulando en velocidad?",
                "¿Vuelve a encender enseguida o hay que esperar 15–30 minutos a que enfríe?",
                "¿Las agujas del tablero caen a cero de golpe?"
            ),
            orderedChecks = listOf(
                "1. Si se apaga en caliente y luego vuelve a encender tras enfriar: sospechar sensor CKP o bomba de combustible (comprobar presión y señal CKP en el momento de la falla).",
                "2. Si se apaga al frenar o en baja: revisar cuerpo de aceleración, IAC/ETC y fugas de vacío.",
                "3. Si el tablero se apaga por completo: revisar bornes, interruptor de ignición, relé principal y masas de carrocería."
            ),
            criticalRule = "Si se apaga en marcha, se pierde asistencia hidráulica/eléctrica de dirección y reserva de vacío de frenos: apartarse con seguridad."
        ),
        SymptomTree(
            id = "loss_power",
            symptomTitle = "Pierde fuerza / modo emergencia",
            iconHint = "speed",
            clarifyingQuestions = listOf(
                "¿El motor no pasa de 2,500–3,000 RPM (modo Limp Home)?",
                "¿Sube de revoluciones pero el vehículo no avanza (patina embrague o transmisión)?",
                "¿En vehículos turbo/diésel silba fuerte o echa humo negro/blanco?"
            ),
            orderedChecks = listOf(
                "1. Leer códigos OBD2 en ECU y TCM (sensores APP/TPS, boost turbo, MAF o presión de riel activan modo protegido).",
                "2. Medir presión de combustible bajo carga (bomba débil o filtro tapado).",
                "3. En motores turbo: revisar mangueras de intercooler sueltas/rajadas y actuador wastegate/VGT.",
                "4. Verificar si el catalizador o DPF está obstruido (alta contrapresión)."
            ),
            criticalRule = "Prohibido perforar o vaciar catalizadores/DPF: diagnostica primero mezcla, turbo y sensores."
        ),
        SymptomTree(
            id = "overheating",
            symptomTitle = "Se calienta",
            iconHint = "thermostat",
            clarifyingQuestions = listOf(
                "¿Se calienta solo en tráfico lento o también en carretera?",
                "¿Encienden ambos electroventiladores cuando pasa de 95°C–100°C o al activar el A/C?",
                "¿Baja el nivel de refrigerante o hay burbujas en el depósito?"
            ),
            orderedChecks = listOf(
                "1. ESPERAR A QUE ENFRÍE antes de revisar nivel en radiador/depósito.",
                "2. Verificar encendido real de electroventiladores, fusibles, relés y señal ECT.",
                "3. Comprobar apertura de termostato (temperatura pareja en manguera superior e inferior tras calentar).",
                "4. Realizar prueba de presión del sistema de enfriamiento (buscar fugas o tapa que no sella) y prueba química de gases CO2 si hay sospecha de empaque de culata."
            ),
            criticalRule = "ADVERTENCIA TÉRMICA: Nunca abras la tapa del radiador con el motor caliente; el vapor a presión causa quemaduras graves."
        ),
        SymptomTree(
            id = "noises",
            symptomTitle = "Hace ruido",
            iconHint = "graphic_eq",
            clarifyingQuestions = listOf(
                "¿El ruido aumenta con las RPM del motor (detenido) o únicamente con la velocidad del carro al rodar?",
                "¿Suena al girar el volante, al frenar, o al pasar por baches?"
            ),
            orderedChecks = listOf(
                "1. Ruido al acelerar detenido: revisar correa, tensor, polea de alternador (clutch OAD) o nivel de aceite.",
                "2. Ruido que aumenta con velocidad al rodar: sospechar balero/rodamiento de rueda o llanta deformada.",
                "3. Golpe seco en baches: revisar bieletas de barra estabilizadora, rótulas, bujes de tijera y amortiguadores.",
                "4. Chirrido metálico al frenar: medir espesor de pastillas y estado de discos."
            ),
            criticalRule = "Si trabajas debajo del carro buscando ruidos o holguras, usa siempre torres de seguridad sobre suelo firme."
        ),
        SymptomTree(
            id = "transmission_issue",
            symptomTitle = "No cambia bien la transmisión",
            iconHint = "settings",
            clarifyingQuestions = listOf(
                "¿Da golpes bruscos al pasar a D/R, patina entre cambios, o se queda trabada en una sola marcha?",
                "¿Es caja automática tradicional, CVT, DCT o manual?"
            ),
            orderedChecks = listOf(
                "1. Escanear módulo TCM directamente y verificar comunicación CAN con motor.",
                "2. Inspeccionar nivel y estado del fluido exacto según procedimiento térmico del modelo (35°C–60°C).",
                "3. Verificar sensores de velocidad (ISS/OSS) y rango de palanca (TR/inhibidor) en datos en vivo.",
                "4. Confirmar voltaje de batería sano (caídas de tensión alteran solenoides)."
            ),
            criticalRule = "Jamás rellenes una CVT o DCT con aceite ATF genérico rojo: destruye correa metálica o embragues."
        ),
        SymptomTree(
            id = "high_fuel",
            symptomTitle = "Consume mucha gasolina",
            iconHint = "local_gas_station",
            clarifyingQuestions = listOf(
                "¿Notas olor a gasolina cruda, humo negro en escape o el motor tarda en calentar?",
                "¿Cuándo se cambiaron por última vez filtro de aire y bujías?"
            ),
            orderedChecks = listOf(
                "1. Revisar en escáner lectura de temperatura ECT (termostato abierto deja motor en lazo abierto rico).",
                "2. Analizar STFT/LTFT y lectura de sensor MAF/MAP y O2 B1S1.",
                "3. Comprobar presión de neumáticos y frenos que no queden parcialmente frenados.",
                "4. Inspeccionar bujías, filtro de aire e inyectores con goteo."
            ),
            criticalRule = "Un termostato atascado abierto o llantas bajas duplican el gasto antes de que falle un inyector."
        ),
        SymptomTree(
            id = "battery_drain",
            symptomTitle = "Descarga la batería",
            iconHint = "battery_alert",
            clarifyingQuestions = listOf(
                "¿Se descarga durante la noche estando estacionado o mientras conduces?",
                "¿Se instalaron recientemente alarmas, radios Android, cámaras o luces LED?"
            ),
            orderedChecks = listOf(
                "1. Probar carga del alternador (13.8–14.5V) y estado de batería (prueba de carga/conductancia).",
                "2. Realizar prueba de consumo parasitario en serie con amperímetro (esperar 20–45 min a que módulos entren en reposo: <50 mA).",
                "3. Si supera 50 mA, medir caída de milivoltios sobre cada fusible (sin sacarlos) para localizar el circuito despierto."
            ),
            criticalRule = "No desconectes el borne de la batería con el motor encendido: genera picos >40V que queman ECUs."
        ),
        SymptomTree(
            id = "electrical_issues",
            symptomTitle = "Problemas eléctricos",
            iconHint = "electrical_services",
            clarifyingQuestions = listOf(
                "¿Falla un solo circuito (ventanas, luces, A/C) o múltiples sistemas de forma intermitente?",
                "¿Ocurre después de lluvia o lavado de motor?"
            ),
            orderedChecks = listOf(
                "1. Inspeccionar fusibles con multímetro en ambos puntos superiores (sin sacarlos innecesariamente).",
                "2. Medir alimentación (+B / IG) y caída de voltaje en masas (máximo 0.1–0.2 V).",
                "3. Revisar sulfatación por agua en caja de fusibles, BCM o pasamuros de puerta."
            ),
            criticalRule = "Usa multímetro o lámpara lógica LED de alta impedancia en líneas de computadora; nunca bombillos halógenos en pines ECU."
        ),
        SymptomTree(
            id = "multiple_warning_lights",
            symptomTitle = "Varias luces del tablero encendidas",
            iconHint = "dashboard",
            clarifyingQuestions = listOf(
                "¿Se encendieron juntas Check Engine + ABS + Control de Tracción/VSC o Dirección?",
                "¿El voltaje de batería bajó recientemente o se pasó corriente?"
            ),
            orderedChecks = listOf(
                "1. Medir primero voltaje de batería y rizado de alternador (voltaje bajo dispara códigos U0xxx en cadena).",
                "2. Hacer escaneo completo de todos los módulos (ECM, TCM, ABS, BCM, EPS).",
                "3. Identificar el código raíz (ejemplo: falla de sensor ABS o P0101 en Toyota/Subaru desactiva VSC/TRAC por seguridad).",
                "4. Verificar red CAN (60 Ω entre pines 6 y 14 con batería desconectada)."
            ),
            criticalRule = "Muchas marcas encienden VSC/ABS automáticamente cuando hay una falla de motor: corrige primero la causa raíz."
        )
    )

    data class ManualMeasurementInput(
        val batteryRestV: Double?,
        val batteryCrankV: Double?,
        val alternatorLoadV: Double?,
        val ref5v: Double?,
        val groundDropMv: Double?,
        val parasiticMa: Double?,
        val fuelPressurePsi: Double?,
        val ectTempC: Double?
    )

    data class MeasurementEvaluation(
        val parameter: String,
        val measured: String,
        val specRange: String,
        val status: String, // OK, ADVERTENCIA, FALLA
        val recommendation: String
    )

    fun evaluateManualReadings(
        input: ManualMeasurementInput,
        fuelType: String
    ): List<MeasurementEvaluation> {
        val results = mutableListOf<MeasurementEvaluation>()
        input.batteryRestV?.let { v ->
            val (status, rec) = when {
                v >= 12.4 -> "OK" to "Estado de carga saludable en reposo (75%–100%)."
                v >= 12.0 -> "ADVERTENCIA" to "Batería parcialmente descargada (~25%–50%). Recargar antes de diagnosticar módulos."
                else -> "FALLA" to "Voltaje crítico (<12.0V). Cargar batería y realizar prueba de capacidad/celda dañada."
            }
            results += MeasurementEvaluation("Batería en reposo", "$v V", "12.40 – 12.75 V", status, rec)
        }
        input.batteryCrankV?.let { v ->
            val (status, rec) = when {
                v >= 10.0 -> "OK" to "Caída normal durante el arranque."
                v >= 9.6 -> "ADVERTENCIA" to "En el límite inferior; limpiar bornes y probar salud de batería."
                else -> "FALLA" to "Caída severa al dar arranque (<9.6V). Batería sulfatada o arranque consumiendo exceso de amperaje."
            }
            results += MeasurementEvaluation("Voltaje durante arranque", "$v V", ">= 9.6 V", status, rec)
        }
        input.alternatorLoadV?.let { v ->
            val (status, rec) = when {
                v in 13.5..14.8 -> "OK" to "Regulador y carga del alternador dentro de rango."
                v > 14.8 -> "FALLA" to "Sobrecarga (>14.8V): riesgo de dañar batería y módulos. Revisar regulador y cable sense."
                else -> "FALLA" to "Carga insuficiente (<13.5V). Revisar correa, fusible ALT, caída de voltaje en B+/masa y alternador."
            }
            results += MeasurementEvaluation("Carga de alternador (con carga)", "$v V", "13.50 – 14.70 V", status, rec)
        }
        input.ref5v?.let { v ->
            val (status, rec) = when {
                v in 4.85..5.15 -> "OK" to "Referencia regulada de 5V de la ECU estable."
                v < 4.85 -> "FALLA" to "Referencia de 5V caída: posible sensor (MAP/TPS/APP/Presión AC) en cortocircuito tirando la línea abajo. Desconectar uno por uno."
                else -> "FALLA" to "Voltaje superior a 5.15V en línea de referencia: riesgo de daño por corto a 12V."
            }
            results += MeasurementEvaluation("Referencia de sensores 5V", "$v V", "4.85 – 5.15 V", status, rec)
        }
        input.groundDropMv?.let { mv ->
            val (status, rec) = when {
                mv <= 100.0 -> "OK" to "Excelente continuidad en circuito de masa bajo carga."
                mv <= 250.0 -> "ADVERTENCIA" to "Resistencia ligera en tierra; limpiar terminales de masa."
                else -> "FALLA" to "Caída excesiva (>250 mV). Cable de masa oxidado, flojo o sulfatado."
            }
            results += MeasurementEvaluation("Caída de voltaje en masa", "$mv mV", "<= 100 mV (0.1 V)", status, rec)
        }
        input.parasiticMa?.let { ma ->
            val (status, rec) = when {
                ma <= 50.0 -> "OK" to "Consumo en reposo normal tras 30 minutos de dormir módulos."
                ma <= 120.0 -> "ADVERTENCIA" to "Consumo ligeramente elevado; confirmar si todos los módulos durmieron o si hay accesorio encendido."
                else -> "FALLA" to "Fuga parasitaria confirmada (>120 mA). Medir caída de mV sobre fusibles para hallar el circuito activo."
            }
            results += MeasurementEvaluation("Consumo parasitario", "$ma mA", "<= 50 mA (0.05 A)", status, rec)
        }
        input.fuelPressurePsi?.let { psi ->
            val isDieselOrGdi = fuelType.contains("Diésel", true)
            val rangeLabel = if (isDieselOrGdi) "Baja presión feed: 50–85 PSI (Riel CRDI: ver escáner >3,500 PSI)" else "MPI típico: 40–62 PSI"
            val (status, rec) = when {
                isDieselOrGdi && psi in 45.0..95.0 -> "OK" to "Presión de bomba de transferencia (baja presión) en rango."
                !isDieselOrGdi && psi in 38.0..65.0 -> "OK" to "Presión de riel MPI en rango estándar (confirmar dato específico del modelo)."
                psi < 35.0 -> "FALLA" to "Presión baja: revisar bomba, filtro tapado, regulador o fuga interna en inyectores."
                else -> "ADVERTENCIA" to "Presión fuera de banda MPI estándar; confirmar si el vehículo es GDI/retorno o revisar regulador."
            }
            results += MeasurementEvaluation("Presión de combustible", "$psi PSI", rangeLabel, status, rec)
        }
        input.ectTempC?.let { temp ->
            val (status, rec) = when {
                temp in 82.0..103.0 -> "OK" to "Temperatura de operación térmica normal del motor."
                temp < 78.0 -> "ADVERTENCIA" to "Motor frío o termostato atascado abierto (si ya rodó >15 min)."
                else -> "FALLA" to "Sobrecalentamiento (>103°C). Verificar electroventiladores, nivel en frío, bomba de agua y termostato."
            }
            results += MeasurementEvaluation("Temperatura refrigerante (ECT)", "$temp °C", "85 – 100 °C (en caliente)", status, rec)
        }
        return results
    }
}
