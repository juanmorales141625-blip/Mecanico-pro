package com.example.data.hardware

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.InputStream
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.util.UUID

data class PairedBtDeviceInfo(
    val name: String,
    val address: String
)

data class UsbDeviceInfo(
    val deviceName: String,
    val productName: String,
    val vendorId: Int,
    val productId: Int,
    val categoryHint: String
)

data class ObdConnectionResult(
    val isConnected: Boolean,
    val transportLabel: String,
    val rawResponse: String,
    val parsedVoltage: String? = null,
    val parsedRpm: String? = null,
    val parsedEct: String? = null,
    val parsedDtcs: List<String> = emptyList(),
    val errorDetail: String? = null
)

data class CompatibleEquipmentSpec(
    val category: String,
    val modelsExamples: String,
    val protocolOrInterface: String,
    val requirements: String,
    val warningNote: String
)

object ObdHardwareManager {
    private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    val compatibleDevicesDirectory: List<CompatibleEquipmentSpec> = listOf(
        CompatibleEquipmentSpec(
            "Escáner OBD2 Bluetooth",
            "OBDLink MX+, Vgate iCar Pro, ELM327 v1.5 (Chip PIC18F25K80)",
            "Bluetooth Classic SPP / BLE",
            "Emparejar primero en Ajustes Bluetooth del teléfono, otorgar permiso Dispositivos Cercanos y tener ignición en ON.",
            "Evitar clones baratos ELM327 v2.1 que omiten comandos CAN ISO 15765."
        ),
        CompatibleEquipmentSpec(
            "Escáner OBD2 Wi-Fi",
            "Vgate iCar Pro Wi-Fi, ELM327 Wi-Fi TCP",
            "TCP/IP Socket (típico 192.168.0.10:35000)",
            "Conectarse a la red Wi-Fi creada por el adaptador OBD2 antes de presionar Conectar.",
            "Desactivar datos móviles si Android bloquea tráfico hacia IP local sin internet."
        ),
        CompatibleEquipmentSpec(
            "Adaptadores USB OTG (OBD2 / J2534)",
            "OBDLink EX USB, Cables FTDI / CH340 / CP2102 USB-Serial",
            "USB Host OTG (5V)",
            "Requiere teléfono compatible con USB OTG y adaptador USB-C a USB-A.",
            "Recomendado para diagnósticos estables y programación/codificación en PC."
        ),
        CompatibleEquipmentSpec(
            "Multímetros Digitales Compatibles",
            "Fluke 87V / 115, UNI-T UT61E+, Pokit Pro (BLE), Klein MM700",
            "Lectura manual o Bluetooth BLE (según modelo)",
            "Impedancia mínima de 10 MΩ para proteger circuitos de computadora ECU.",
            "Para vehículos Híbridos/Eléctricos es obligatorio categoría CAT III 1000V."
        ),
        CompatibleEquipmentSpec(
            "Osciloscopios Automotrices",
            "Hantek 1008C, Hantek 2D72, PicoScope 2204A/4425A, Tablet Scope",
            "USB OTG / Importación de capturas CSV en esta app",
            "Mínimo 2 canales, atenuador 10:1 o 20:1 para primarios de bobina/inyectores (>60V).",
            "NUNCA conectar punta directa x1 al primario de bobina o inyector sin atenuador: daña el osciloscopio."
        ),
        CompatibleEquipmentSpec(
            "Cámaras Endoscópicas y Térmicas",
            "Endoscopios USB UVC (Depstech/Teslong), FLIR One, Seek Thermal",
            "USB-C UVC / App o visor térmico compatible",
            "Soporte UVC OTG en Android para endoscopios; ingreso de hallazgos en ficha técnica.",
            "Esperar que el cilindro/escape enfríe antes de introducir sonda endoscópica por orificio de bujía."
        ),
        CompatibleEquipmentSpec(
            "Manómetros Digitales y Probadores de Batería",
            "Manómetro combustible 0–150 PSI, Ancel BA101 / Konnwei KW208 / Midtronics",
            "Lectura manual directa hacia Diagnóstico -> Lectura Manual",
            "Acoples rápidos SAE/métricos para riel de combustible y prueba de conductancia CCA.",
            "Aliviar presión del riel de gasolina antes de instalar la T del manómetro."
        )
    )

    @SuppressLint("MissingPermission")
    fun listPairedBluetoothDevices(context: Context): List<PairedBtDeviceInfo> {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter: BluetoothAdapter = manager?.adapter ?: return emptyList()
        return try {
            adapter.bondedDevices?.map { device: BluetoothDevice ->
                PairedBtDeviceInfo(
                    name = device.name ?: "Dispositivo Bluetooth",
                    address = device.address ?: ""
                )
            } ?: emptyList()
        } catch (_: SecurityException) {
            emptyList()
        }
    }

    fun scanUsbDevices(context: Context): List<UsbDeviceInfo> {
        val usbManager = context.getSystemService(Context.USB_SERVICE) as? UsbManager ?: return emptyList()
        return usbManager.deviceList.values.map { dev: UsbDevice ->
            val hint = when (dev.vendorId) {
                0x0403 -> "Adaptador USB Serial FTDI (Compatible ELM327 USB)"
                0x1A86 -> "Adaptador USB CH340 (Cable OBD2 / Arduino)"
                0x10C4 -> "Adaptador USB CP210x (OBD2 / Diagnóstico)"
                0x04B4, 0x0547 -> "Posible Osciloscopio USB (ej. Hantek)"
                else -> if (dev.deviceClass == 239 || dev.deviceClass == 14) "Cámara USB UVC / Endoscopio" else "Dispositivo USB OTG"
            }
            UsbDeviceInfo(
                deviceName = dev.deviceName,
                productName = dev.productName ?: "Dispositivo USB ${dev.vendorId}:${dev.productId}",
                vendorId = dev.vendorId,
                productId = dev.productId,
                categoryHint = hint
            )
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun queryBluetoothElm327(
        context: Context,
        macAddress: String
    ): ObdConnectionResult = withContext(Dispatchers.IO) {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter = manager?.adapter
            ?: return@withContext ObdConnectionResult(false, "Bluetooth ELM327", "", errorDetail = "Adaptador Bluetooth no disponible en este dispositivo.")

        var socket: BluetoothSocket? = null
        try {
            val device = adapter.getRemoteDevice(macAddress)
            socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
            withTimeout(8_000L) {
                socket.connect()
            }
            val result = runElm327Session(socket.inputStream, socket.outputStream, "Bluetooth SPP ($macAddress)")
            result
        } catch (e: SecurityException) {
            ObdConnectionResult(false, "Bluetooth ELM327", "", errorDetail = "Permiso Bluetooth denegado: ${e.localizedMessage}")
        } catch (e: Exception) {
            ObdConnectionResult(false, "Bluetooth ELM327", "", errorDetail = "No se pudo conectar al adaptador ($macAddress): ${e.localizedMessage ?: "verifica que el adaptador esté conectado al puerto OBD2 con ignición ON"}.")
        } finally {
            try { socket?.close() } catch (_: Exception) {}
        }
    }

    suspend fun queryWifiElm327(
        host: String = "192.168.0.10",
        port: Int = 35000
    ): ObdConnectionResult = withContext(Dispatchers.IO) {
        var socket: Socket? = null
        try {
            socket = Socket()
            socket.connect(InetSocketAddress(host, port), 5_000)
            socket.soTimeout = 4_000
            runElm327Session(socket.getInputStream(), socket.getOutputStream(), "Wi-Fi TCP ($host:$port)")
        } catch (e: Exception) {
            ObdConnectionResult(
                isConnected = false,
                transportLabel = "Wi-Fi ELM327 ($host:$port)",
                rawResponse = "",
                errorDetail = "No hay respuesta en $host:$port (${e.localizedMessage ?: "conecta el teléfono al Wi-Fi del escáner OBD2"})."
            )
        } finally {
            try { socket?.close() } catch (_: Exception) {}
        }
    }

    private fun runElm327Session(
        input: InputStream,
        output: OutputStream,
        label: String
    ): ObdConnectionResult {
        val log = StringBuilder()
        fun sendCmd(cmd: String): String {
            output.write("$cmd\r".toByteArray(Charsets.US_ASCII))
            output.flush()
            val buf = StringBuilder()
            val start = System.currentTimeMillis()
            while (System.currentTimeMillis() - start < 2000) {
                if (input.available() > 0) {
                    val b = input.read()
                    if (b == -1) break
                    val ch = b.toChar()
                    if (ch == '>') break
                    buf.append(ch)
                } else {
                    Thread.sleep(30)
                }
            }
            val resp = buf.toString().trim()
            log.appendLine("> $cmd\n$resp")
            return resp
        }

        val atz = sendCmd("ATZ")
        sendCmd("ATE0")
        sendCmd("ATSP0")
        val volt = sendCmd("ATRV")
        val rpmRaw = sendCmd("010C")
        val ectRaw = sendCmd("0105")
        val dtcRaw = sendCmd("03")

        val parsedRpm = parseObdRpm(rpmRaw)
        val parsedEct = parseObdEct(ectRaw)
        val parsedDtcs = parseMode03Dtcs(dtcRaw)

        return ObdConnectionResult(
            isConnected = atz.isNotBlank() || volt.isNotBlank(),
            transportLabel = label,
            rawResponse = log.toString(),
            parsedVoltage = volt.takeIf { it.isNotBlank() },
            parsedRpm = parsedRpm,
            parsedEct = parsedEct,
            parsedDtcs = parsedDtcs
        )
    }

    private fun parseObdRpm(raw: String): String? {
        val bytes = raw.replace("\r", " ").replace("\n", " ").trim().split(Regex("\\s+"))
        val idx = bytes.indexOf("41")
        if (idx >= 0 && idx + 3 < bytes.size && bytes[idx + 1] == "0C") {
            val a = bytes[idx + 2].toIntOrNull(16) ?: return null
            val b = bytes[idx + 3].toIntOrNull(16) ?: return null
            return "${((a * 256) + b) / 4} RPM"
        }
        return null
    }

    private fun parseObdEct(raw: String): String? {
        val bytes = raw.replace("\r", " ").replace("\n", " ").trim().split(Regex("\\s+"))
        val idx = bytes.indexOf("41")
        if (idx >= 0 && idx + 2 < bytes.size && bytes[idx + 1] == "05") {
            val a = bytes[idx + 2].toIntOrNull(16) ?: return null
            return "${a - 40} °C"
        }
        return null
    }

    private fun parseMode03Dtcs(raw: String): List<String> {
        val bytes = raw.replace("\r", " ").replace("\n", " ").trim().split(Regex("\\s+"))
        val idx = bytes.indexOf("43")
        if (idx < 0) return emptyList()
        val dtcs = mutableListOf<String>()
        var i = idx + 1
        while (i + 1 < bytes.size) {
            val b1 = bytes[i].toIntOrNull(16) ?: break
            val b2 = bytes[i + 1].toIntOrNull(16) ?: break
            if (b1 != 0 || b2 != 0) {
                val prefix = when ((b1 and 0xC0) shr 6) {
                    0 -> "P"
                    1 -> "C"
                    2 -> "B"
                    else -> "U"
                }
                val d1 = (b1 and 0x30) shr 4
                val d2 = b1 and 0x0F
                val d3 = (b2 and 0xF0) shr 4
                val d4 = b2 and 0x0F
                dtcs += "$prefix$d1${d2.toString(16).uppercase()}${d3.toString(16).uppercase()}${d4.toString(16).uppercase()}"
            }
            i += 2
        }
        return dtcs
    }
}
