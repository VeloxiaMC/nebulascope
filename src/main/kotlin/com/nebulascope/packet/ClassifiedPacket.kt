package com.nebulascope.packet

/**
 * @author xRookieFight
 * @date 23/02/2026
 */
sealed class ClassifiedPacket {
    data class Known(val type: RakNetPacketType, val label: String) : ClassifiedPacket()
    data class FrameSet(val sequenceNumber: String, val gamePacket: BedrockGamePacketType?) : ClassifiedPacket()
    data class Unknown(val firstByte: Byte) : ClassifiedPacket()
}