package com.nebulascope

import com.nebulascope.listener.UdpListener
import com.nebulascope.metrics.TrafficMetrics
import com.nebulascope.output.ConsoleLogger
import kotlinx.coroutines.*

/**
 * @author xRookieFight
 * @date 23/02/2026
 */
fun main(args: Array<String>) {
    val config = parseArgs(args)
    val metrics = TrafficMetrics()
    val listener = UdpListener(config.port, config.verbose, metrics)

    println("""
        
  ███╗   ██╗███████╗██████╗ ██╗   ██╗██╗      █████╗ ███████╗ ██████╗ ██████╗ ██████╗ ███████╗
  ████╗  ██║██╔════╝██╔══██╗██║   ██║██║     ██╔══██╗██╔════╝██╔════╝██╔═══██╗██╔══██╗██╔════╝
  ██╔██╗ ██║█████╗  ██████╔╝██║   ██║██║     ███████║███████╗██║     ██║   ██║██████╔╝█████╗  
  ██║╚██╗██║██╔══╝  ██╔══██╗██║   ██║██║     ██╔══██║╚════██║██║     ██║   ██║██╔═══╝ ██╔══╝  
  ██║ ╚████║███████╗██████╔╝╚██████╔╝███████╗██║  ██║███████║╚██████╗╚██████╔╝██║     ███████╗
  ╚═╝  ╚═══╝╚══════╝╚═════╝  ╚═════╝ ╚══════╝╚═╝  ╚═╝╚══════╝ ╚═════╝ ╚═════╝ ╚═╝     ╚══════╝
  Bedrock RakNet Packet Inspector
    """.trimIndent())

    ConsoleLogger.logInfo("Port: ${config.port} | Verbose: ${config.verbose} | Metrics interval: ${config.metricsIntervalSec}s")

    listener.start()

    val metricsJob = CoroutineScope(Dispatchers.Default).launch {
        while (isActive) {
            delay(config.metricsIntervalSec * 1000)
            ConsoleLogger.logMetrics(metrics.snapshot())
        }
    }

    Runtime.getRuntime().addShutdownHook(Thread {
        ConsoleLogger.logInfo("Shutting down NebulaScope...")
        metricsJob.cancel()
        listener.stop()
        ConsoleLogger.logMetrics(metrics.snapshot())
    })

    runBlocking { awaitCancellation() }
}
