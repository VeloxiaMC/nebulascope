package com.nebulascope

/**
 * @author xRookieFight
 * @date 23/02/2026
 */
data class NebulaConfig(
    val port: Int = 19132,
    val verbose: Boolean = false,
    val metricsIntervalSec: Long = 5
)

fun parseArgs(args: Array<String>): NebulaConfig {
    var port = 19132
    var verbose = false
    var interval = 5L
    var i = 0
    while (i < args.size) {
        when (args[i]) {
            "--port", "-p" -> port = args.getOrNull(++i)?.toIntOrNull() ?: port
            "--verbose", "-v" -> verbose = true
            "--interval", "-i" -> interval = args.getOrNull(++i)?.toLongOrNull() ?: interval
        }
        i++
    }
    return NebulaConfig(port, verbose, interval)
}
