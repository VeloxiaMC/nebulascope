package com.nebulascope.listener

import com.nebulascope.classifier.classifyPacket
import com.nebulascope.metrics.TrafficMetrics
import com.nebulascope.output.ConsoleLogger
import kotlinx.coroutines.*
import java.net.DatagramPacket
import java.net.DatagramSocket

/**
 * @author xRookieFight
 * @date 23/02/2026
 */
class UdpListener(
    private val port: Int,
    private val verbose: Boolean,
    private val metrics: TrafficMetrics,
    private val bufferSize: Int = 65535
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    fun start() {
        scope.launch {
            runCatching {
                DatagramSocket(port).use { socket ->
                    ConsoleLogger.logInfo("NebulaScope listening on UDP port $port")
                    ConsoleLogger.logInfo("Verbose mode: $verbose")
                    val buf = ByteArray(bufferSize)
                    val dgram = DatagramPacket(buf, buf.size)
                    while (isActive) {
                        socket.receive(dgram)
                        val data = dgram.data.copyOf(dgram.length)
                        val source = "${dgram.address.hostAddress}:${dgram.port}"
                        val classified = classifyPacket(data)
                        metrics.record(classified, data.size)
                        ConsoleLogger.logPacket(source, data.size, classified, verbose, data)
                    }
                }
            }.onFailure { e ->
                ConsoleLogger.logError("Listener error: ${e.message}")
            }
        }
    }

    fun stop() {
        scope.cancel()
        ConsoleLogger.logInfo("Listener stopped.")
    }
}
