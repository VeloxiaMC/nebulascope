package com.nebulascope.classifier

import com.nebulascope.packet.BedrockGamePacketType
import com.nebulascope.packet.ClassifiedPacket
import com.nebulascope.packet.RakNetPacketType

/**
 * @author xRookieFight
 * @date 23/02/2026
 */
fun classifyPacket(data: ByteArray): ClassifiedPacket {
    if (data.isEmpty()) return ClassifiedPacket.Unknown(0x00)
    val id = data[0]

    if (id in 0x80.toByte()..0x8F.toByte()) {
        val seq = if (data.size >= 4) {
            val s = ((data[1].toInt() and 0xFF) or
                    ((data[2].toInt() and 0xFF) shl 8) or
                    ((data[3].toInt() and 0xFF) shl 16))
            "0x%06X".format(s)
        } else "N/A"
        val gamePacket = extractGamePacketId(data)
        return ClassifiedPacket.FrameSet(seq, gamePacket)
    }

    val type = RakNetPacketType.entries.firstOrNull { it.id == id && it != RakNetPacketType.UNKNOWN }
    return if (type != null) ClassifiedPacket.Known(type, type.label)
    else ClassifiedPacket.Unknown(id)
}

private fun extractGamePacketId(data: ByteArray): BedrockGamePacketType? {
    // RakNet Frame Set layout:
    // [0]      packet ID (0x80–0x8F)
    // [1..3] sequence number (3 bytes LE)
    // [4]      reliability flags
    // [5..6] payload length in bits (2 bytes BE)
    // Then optional fields based on a reliability type, before the payload.
    // Reliable: +3 bytes message index
    // Sequenced: +3 bytes sequencing index + 1 byte ordering channel
    // Ordered: +3 bytes ordering index + 1 byte ordering channel
    // After headers comes the Bedrock game packet wrapped in a 0xFE prefix.

    if (data.size < 7) return null
    val reliability = (data[4].toInt() and 0xFF) shr 5

    var offset = 7
    // message index present for reliability >= 2 (reliable, reliable ordered, etc.)
    if (reliability in 2..7) offset += 3
    // sequencing index present for reliability == 1 or 3
    if (reliability == 1 || reliability == 3) offset += 3
    // ordering index + channel present for reliability == 1, 3, 4, 5, 7
    if (reliability in listOf(1, 3, 4, 5, 7)) offset += 4

    if (data.size <= offset) return null
    // bedrock wraps game packets with 0xFE as the frame payload marker
    if (data[offset] != 0xFE.toByte()) return null
    offset++

    // game packet ID is a ULEB128 varint - decode up to 2 bytes (sufficient for all known IDs)
    if (data.size <= offset) return null
    var gameId = data[offset].toInt() and 0x7F
    if (data[offset].toInt() and 0x80 != 0) {
        offset++
        if (data.size <= offset) return null
        gameId = gameId or ((data[offset].toInt() and 0x7F) shl 7)
    }

    return BedrockGamePacketType.fromId(gameId)
}