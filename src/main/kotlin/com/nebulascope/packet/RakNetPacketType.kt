package com.nebulascope.packet

/**
 * @author xRookieFight
 * @date 23/02/2026
 */
enum class RakNetPacketType(val id: Byte, val label: String) {
    UNCONNECTED_PING(0x01.toByte(), "Unconnected Ping"),
    UNCONNECTED_PONG(0x1C.toByte(), "Unconnected Pong"),
    OPEN_CONNECTION_REQUEST_1(0x05.toByte(), "Open Connection Request 1"),
    OPEN_CONNECTION_REPLY_1(0x06.toByte(), "Open Connection Reply 1"),
    OPEN_CONNECTION_REQUEST_2(0x07.toByte(), "Open Connection Request 2"),
    OPEN_CONNECTION_REPLY_2(0x08.toByte(), "Open Connection Reply 2"),
    ACK(0xC0.toByte(), "ACK"),
    NACK(0xA0.toByte(), "NACK"),
    UNKNOWN(0x00.toByte(), "Unknown");

    companion object {
        private val lookup = entries.associateBy { it.id }
        fun fromId(id: Byte) = lookup[id] ?: UNKNOWN
    }
}