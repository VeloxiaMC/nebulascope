package com.nebulascope.output

/**
 * @author xRookieFight
 * @date 23/02/2026
 */
object HexDump {

    fun format(data: ByteArray): String {
        val sb = StringBuilder()
        val chunkSize = 16
        sb.appendLine("  Length: ${data.size} bytes")
        for (i in data.indices step chunkSize) {
            val chunk = data.copyOfRange(i, minOf(i + chunkSize, data.size))
            val offset = "%08X".format(i)
            val hex = chunk.joinToString(" ") { "%02X".format(it) }.padEnd(chunkSize * 3 - 1)
            val ascii = chunk.map { b ->
                val c = (b.toInt() and 0xFF).toChar()
                if (c.isLetterOrDigit() || c in "!@#\$%^&*()-_=+[]{}|;':\",./<>? ") c else '.'
            }.joinToString("")
            sb.appendLine("  $offset  $hex  |$ascii|")
        }
        return sb.toString()
    }
}
