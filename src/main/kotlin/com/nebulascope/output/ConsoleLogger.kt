package com.nebulascope.output

import com.nebulascope.objects.MetricsSnapshot
import com.nebulascope.packet.ClassifiedPacket
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * @author xRookieFight
 * @date 23/02/2026
 */
object ConsoleLogger {

    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss.SSS")
        .withZone(ZoneId.systemDefault())

    private fun timestamp() = timeFormatter.format(Instant.now())

    private fun typeTag(packet: ClassifiedPacket): String = when (packet) {
        is ClassifiedPacket.Known -> "\u001B[36m[${packet.label}]\u001B[0m"
        is ClassifiedPacket.FrameSet -> "\u001B[34m[Frame Set | seq=${packet.sequenceNumber}]\u001B[0m"
        is ClassifiedPacket.Unknown -> "\u001B[33m[Unknown 0x%02X]\u001B[0m".format(packet.firstByte.toInt() and 0xFF)
    }

    fun logPacket(
        source: String,
        size: Int,
        packet: ClassifiedPacket,
        verbose: Boolean,
        rawData: ByteArray
    ) {
        println("\u001B[90m[${timestamp()}]\u001B[0m \u001B[32m$source\u001B[0m ${typeTag(packet)} ${size}B")
        if (verbose) {
            println(HexDump.format(rawData))
        }
    }

    fun logMetrics(snapshot: MetricsSnapshot) {
        println()
        println("\u001B[35m╔══════════════════ NebulaScope Metrics ══════════════════╗\u001B[0m")
        println("\u001B[35m║\u001B[0m  Packets/sec : \u001B[33m${snapshot.packetsPerSecond}\u001B[0m")
        println("\u001B[35m║\u001B[0m  Total       : \u001B[33m${snapshot.totalPackets}\u001B[0m")
        println("\u001B[35m║\u001B[0m  Avg size    : \u001B[33m${"%.1f".format(snapshot.averagePacketSize)}B\u001B[0m")
        println("\u001B[35m║\u001B[0m  Largest     : \u001B[33m${snapshot.largestPacket}B\u001B[0m")
        println("\u001B[35m║\u001B[0m  Distribution:")
        snapshot.typeDistribution.forEach { (type, count) ->
            println("\u001B[35m║\u001B[0m    \u001B[36m%-32s\u001B[0m %d".format(type, count))
        }
        println("\u001B[35m╚══════════════════════════════════════════════════════════╝\u001B[0m")
        println()
    }

    fun logInfo(msg: String) = println("\u001B[90m[${timestamp()}]\u001B[0m \u001B[32m[INFO]\u001B[0m $msg")
    fun logError(msg: String) = println("\u001B[90m[${timestamp()}]\u001B[0m \u001B[31m[ERROR]\u001B[0m $msg")
}
