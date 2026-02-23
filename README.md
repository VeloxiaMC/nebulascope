# NebulaScope

> Bedrock RakNet packet inspection and analysis tool - written in Kotlin.

NebulaScope is a lightweight research tool for observing, classifying, and analyzing unencrypted Minecraft Bedrock Edition UDP traffic at the RakNet layer. It gives developers and researchers a clean, readable window into live traffic without the noise of generic tools like Wireshark.

---

## Features

- **UDP Listener Engine** - binds to a configurable port and captures raw Bedrock datagrams via coroutine-based async loop
- **RakNet Classifier** - identifies packet types by first-byte ID (Ping, Pong, Open Connection handshakes, ACK, NACK, Frame Sets)
- **Game Packet Classifier** - parses inside Frame Set payloads to extract Bedrock game packet types (Login, Move Player, Level Chunk, and 150+ others) via ULEB128 varint decoding
- **Traffic Metrics** - live packets/sec, average size, largest packet, and per-type distribution via a sliding time window
- **Hex Dump Inspector** - offset / hex / ASCII view per packet, toggled with `--verbose`
- **ANSI Console Output** - color-coded, timestamped structured logs

---

## Requirements

- JDK 17+
- Gradle (or use the included `./gradlew` wrapper)

---

## Build

```bash
./gradlew jar
```

Output: `build/libs/nebulascope-1.0.0.jar`

---

## Usage

```bash
java -jar build/libs/nebulascope-1.0.0.jar [options]
```

| Option | Short | Default | Description |
|---|---|---|---|
| `--port` | `-p` | `19132` | UDP port to listen on |
| `--verbose` | `-v` | `false` | Enable per-packet hex dump |
| `--interval` | `-i` | `5` | Metrics print interval (seconds) |

### Examples

```bash
# Basic - listen on default Bedrock port
java -jar nebulascope-1.0.0.jar

# Custom port with hex dumps
java -jar nebulascope-1.0.0.jar --port 25565 --verbose

# Faster metrics refresh
java -jar nebulascope-1.0.0.jar -i 2
```

---

## Sample Output

```
[14:32:01.122] 192.168.1.50:54321 [Unconnected Ping] 18B
[14:32:01.130] 192.168.1.50:54321 [Open Connection Request 1] 1464B
[14:32:01.145] 192.168.1.50:54321 [Frame Set | seq=0x000001] » Login 841B
[14:32:01.201] 192.168.1.50:54321 [Frame Set | seq=0x000002] » Move Player 62B
[14:32:01.210] 192.168.1.50:54321 [ACK] 5B

╔══════════════════ NebulaScope Metrics ══════════════════╗
║  Packets/sec : 47
║  Total       : 1284
║  Avg size    : 312.4B
║  Largest     : 1464B
║  Distribution:
║    Unconnected Ping                   34
║    Frame Set                        1100
║    ACK                               112
║    Open Connection Request 1          38
╚══════════════════════════════════════════════════════════╝
```

**Verbose mode** additionally prints a hex dump under each packet:

```
  Length: 18 bytes
  00000000  01 00 00 00 00 00 00 00  00 FF FF 00 FE FE FE FE  |................|
  00000010  FD FD                                              |..|
```

---

## Project Structure

```
nebulascope/
├── build.gradle.kts
├── settings.gradle.kts
└── src/main/kotlin/com/nebulascope/
    ├── Main.kt                        # Entry point, coroutine orchestration
    ├── Config.kt                      # CLI arg parser, NebulaConfig data class
    ├── listener/
    │   └── UdpListener.kt             # DatagramSocket coroutine loop
    ├── classifier/
    │   └── PacketClassifier.kt        # RakNet + Bedrock game packet classification
    ├── metrics/
    │   └── TrafficMetrics.kt          # Sliding-window counters and snapshots
    └── output/
        ├── ConsoleLogger.kt           # ANSI-colored structured terminal output
        └── HexDump.kt                 # Offset / hex / ASCII dump renderer
```

---

## RakNet Packet Types

| ID | Type |
|---|---|
| `0x01` | Unconnected Ping |
| `0x1C` | Unconnected Pong |
| `0x05` | Open Connection Request 1 |
| `0x06` | Open Connection Reply 1 |
| `0x07` | Open Connection Request 2 |
| `0x08` | Open Connection Reply 2 |
| `0x80–0x8F` | Frame Set (contains game packet) |
| `0xC0` | ACK |
| `0xA0` | NACK |

Frame Set packets are further parsed to extract the Bedrock game packet ID from the payload. 150+ game packet types are supported including `Login`, `Start Game`, `Move Player`, `Level Chunk`, `Player Auth Input`, and more.

---

## Architecture

```
UDP Socket (DatagramSocket)
        │
        ▼
  UdpListener (coroutine)
        │
        ▼
  PacketClassifier
  ├── RakNet ID → Known / FrameSet / Unknown
  └── FrameSet → parse reliability header → 0xFE → ULEB128 varint → BedrockGamePacketType
        │
        ├──▶ TrafficMetrics  (sliding window counters)
        │
        └──▶ ConsoleLogger + HexDump  (output)
```

---