package com.nebulascope.metrics

import com.nebulascope.objects.MetricsSnapshot
import com.nebulascope.packet.ClassifiedPacket
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.ConcurrentLinkedDeque

/**
 * @author xRookieFight
 * @date 23/02/2026
 */
class TrafficMetrics {

    private val totalPackets = AtomicLong(0)
    private val totalBytes = AtomicLong(0)
    private val largestPacket = AtomicLong(0)
    private val typeDistribution = ConcurrentHashMap<String, AtomicLong>()
    private val packetTimestamps = ConcurrentLinkedDeque<Long>()

    fun record(packet: ClassifiedPacket, size: Int) {
        totalPackets.incrementAndGet()
        totalBytes.addAndGet(size.toLong())
        if (size > largestPacket.get()) largestPacket.set(size.toLong())

        val label = when (packet) {
            is ClassifiedPacket.Known -> packet.label
            is ClassifiedPacket.FrameSet -> "Frame Set"
            is ClassifiedPacket.Unknown -> "Unknown (0x%02X)".format(packet.firstByte.toInt() and 0xFF)
        }
        typeDistribution.getOrPut(label) { AtomicLong(0) }.incrementAndGet()

        val now = System.currentTimeMillis()
        packetTimestamps.addLast(now)
        packetTimestamps.removeIf { it < now - 1000 }
    }

    fun snapshot(): MetricsSnapshot {
        val now = System.currentTimeMillis()
        packetTimestamps.removeIf { it < now - 1000 }
        return MetricsSnapshot(
            packetsPerSecond = packetTimestamps.size,
            totalPackets = totalPackets.get(),
            averagePacketSize = if (totalPackets.get() == 0L) 0.0 else totalBytes.get().toDouble() / totalPackets.get(),
            largestPacket = largestPacket.get().toInt(),
            typeDistribution = typeDistribution.mapValues { it.value.get() }.toSortedMap()
        )
    }
}

