package com.nebulascope.objects

/**
 * @author xRookieFight
 * @date 23/02/2026
 */
data class MetricsSnapshot(
    val packetsPerSecond: Int,
    val totalPackets: Long,
    val averagePacketSize: Double,
    val largestPacket: Int,
    val typeDistribution: Map<String, Long>
) {
    override fun toString(): String = super.toString()
}