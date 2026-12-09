package com.arrazyfathan.pocketrig.service.network

import java.net.InetAddress

internal const val IP_VERSION_4 = 4
internal const val IP_VERSION_6 = 6
internal const val PROTOCOL_TCP = 6
internal const val PROTOCOL_UDP = 17

internal const val TCP_FLAG_FIN = 0x01
internal const val TCP_FLAG_SYN = 0x02
internal const val TCP_FLAG_RST = 0x04
internal const val TCP_FLAG_PSH = 0x08
internal const val TCP_FLAG_ACK = 0x10

internal data class FlowKey(
    val version: Int,
    val protocol: Int,
    val clientAddress: InetAddress,
    val clientPort: Int,
    val remoteAddress: InetAddress,
    val remotePort: Int
)

internal class ParsedIpPacket(
    val version: Int,
    val protocol: Int,
    val srcAddress: InetAddress,
    val dstAddress: InetAddress,
    val srcPort: Int,
    val dstPort: Int,
    val tcpFlags: Int,
    val seqNumber: Long,
    val ackNumber: Long,
    val windowSize: Int,
    val payloadOffset: Int,
    val payloadLength: Int,
    val rawBytes: ByteArray
) {
    fun flowKey(): FlowKey = FlowKey(
        version = version,
        protocol = protocol,
        clientAddress = srcAddress,
        clientPort = srcPort,
        remoteAddress = dstAddress,
        remotePort = dstPort
    )

    fun copyPayload(): ByteArray =
        if (payloadLength <= 0) ByteArray(0) else rawBytes.copyOfRange(payloadOffset, payloadOffset + payloadLength)
}

/**
 * Pure Kotlin IPv4 / IPv6 + TCP / UDP packet parser and serializer with RFC 1071 checksums.
 */
internal object IpPacketCodec {
    private const val IPV4_MIN_HEADER = 20
    private const val IPV6_HEADER_SIZE = 40
    private const val UDP_HEADER_SIZE = 8
    private const val TCP_MIN_HEADER = 20
    private const val DEFAULT_TTL = 64
    private const val BYTE_MASK = 0xFF
    private const val SHORT_MASK = 0xFFFF
    private const val WORD_SHIFT = 16
    private const val BYTE_SHIFT = 8

    fun parse(buffer: ByteArray, length: Int): ParsedIpPacket? {
        if (length < IPV4_MIN_HEADER) return null
        val version = (buffer[0].toInt() ushr 4) and 0x0F
        return when (version) {
            IP_VERSION_4 -> parseIpv4(buffer, length)
            IP_VERSION_6 -> parseIpv6(buffer, length)
            else -> null
        }
    }

    private fun parseIpv4(buffer: ByteArray, length: Int): ParsedIpPacket? {
        val headerLen = (buffer[0].toInt() and 0x0F) * 4
        if (headerLen < IPV4_MIN_HEADER || length < headerLen) return null
        val totalLen = readUInt16(buffer, 2).coerceAtMost(length)
        if (totalLen < headerLen) return null
        val protocol = buffer[9].toInt() and BYTE_MASK
        val src = InetAddress.getByAddress(buffer.copyOfRange(12, 16))
        val dst = InetAddress.getByAddress(buffer.copyOfRange(16, 20))
        return parseTransport(IP_VERSION_4, protocol, src, dst, buffer, headerLen, totalLen)
    }

    private fun parseIpv6(buffer: ByteArray, length: Int): ParsedIpPacket? {
        if (length < IPV6_HEADER_SIZE) return null
        val payloadLen = readUInt16(buffer, 4)
        val totalLen = (IPV6_HEADER_SIZE + payloadLen).coerceAtMost(length)
        val protocol = buffer[6].toInt() and BYTE_MASK
        val src = InetAddress.getByAddress(buffer.copyOfRange(8, 24))
        val dst = InetAddress.getByAddress(buffer.copyOfRange(24, 40))
        return parseTransport(IP_VERSION_6, protocol, src, dst, buffer, IPV6_HEADER_SIZE, totalLen)
    }

    private fun parseTransport(
        version: Int,
        protocol: Int,
        src: InetAddress,
        dst: InetAddress,
        buffer: ByteArray,
        transportOffset: Int,
        totalLen: Int
    ): ParsedIpPacket? = when (protocol) {
        PROTOCOL_UDP -> {
            if (totalLen < transportOffset + UDP_HEADER_SIZE) return null
            val srcPort = readUInt16(buffer, transportOffset)
            val dstPort = readUInt16(buffer, transportOffset + 2)
            val udpLen = readUInt16(buffer, transportOffset + 4)
            val payloadOffset = transportOffset + UDP_HEADER_SIZE
            val payloadLength = (udpLen - UDP_HEADER_SIZE).coerceIn(0, (totalLen - payloadOffset).coerceAtLeast(0))
            ParsedIpPacket(
                version = version,
                protocol = protocol,
                srcAddress = src,
                dstAddress = dst,
                srcPort = srcPort,
                dstPort = dstPort,
                tcpFlags = 0,
                seqNumber = 0L,
                ackNumber = 0L,
                windowSize = 0,
                payloadOffset = payloadOffset,
                payloadLength = payloadLength,
                rawBytes = buffer
            )
        }

        PROTOCOL_TCP -> {
            if (totalLen < transportOffset + TCP_MIN_HEADER) return null
            val srcPort = readUInt16(buffer, transportOffset)
            val dstPort = readUInt16(buffer, transportOffset + 2)
            val seq = readUInt32(buffer, transportOffset + 4)
            val ack = readUInt32(buffer, transportOffset + 8)
            val dataOffset = ((buffer[transportOffset + 12].toInt() ushr 4) and 0x0F) * 4
            if (dataOffset < TCP_MIN_HEADER || totalLen < transportOffset + dataOffset) return null
            val flags = buffer[transportOffset + 13].toInt() and BYTE_MASK
            val window = readUInt16(buffer, transportOffset + 14)
            val payloadOffset = transportOffset + dataOffset
            val payloadLength = (totalLen - payloadOffset).coerceAtLeast(0)
            ParsedIpPacket(
                version = version,
                protocol = protocol,
                srcAddress = src,
                dstAddress = dst,
                srcPort = srcPort,
                dstPort = dstPort,
                tcpFlags = flags,
                seqNumber = seq,
                ackNumber = ack,
                windowSize = window,
                payloadOffset = payloadOffset,
                payloadLength = payloadLength,
                rawBytes = buffer
            )
        }

        else -> null
    }

    fun buildUdpPacket(
        version: Int,
        srcAddress: InetAddress,
        srcPort: Int,
        dstAddress: InetAddress,
        dstPort: Int,
        payload: ByteArray,
        payloadLength: Int = payload.size
    ): ByteArray {
        val ipHeaderLen = if (version == IP_VERSION_4) IPV4_MIN_HEADER else IPV6_HEADER_SIZE
        val udpLen = UDP_HEADER_SIZE + payloadLength
        val packet = ByteArray(ipHeaderLen + udpLen)

        writeIpHeader(packet, version, PROTOCOL_UDP, srcAddress, dstAddress, udpLen)
        writeUInt16(packet, ipHeaderLen, srcPort)
        writeUInt16(packet, ipHeaderLen + 2, dstPort)
        writeUInt16(packet, ipHeaderLen + 4, udpLen)
        writeUInt16(packet, ipHeaderLen + 6, 0)
        if (payloadLength > 0) {
            System.arraycopy(payload, 0, packet, ipHeaderLen + UDP_HEADER_SIZE, payloadLength)
        }

        val checksum =
            computeTransportChecksum(version, PROTOCOL_UDP, srcAddress, dstAddress, packet, ipHeaderLen, udpLen)
        writeUInt16(packet, ipHeaderLen + 6, if (checksum == 0) SHORT_MASK else checksum)
        return packet
    }

    @Suppress("LongParameterList")
    fun buildTcpPacket(
        version: Int,
        srcAddress: InetAddress,
        srcPort: Int,
        dstAddress: InetAddress,
        dstPort: Int,
        seqNumber: Long,
        ackNumber: Long,
        flags: Int,
        windowSize: Int,
        payload: ByteArray = ByteArray(0),
        payloadLength: Int = payload.size,
        mssOption: Int? = null
    ): ByteArray {
        val ipHeaderLen = if (version == IP_VERSION_4) IPV4_MIN_HEADER else IPV6_HEADER_SIZE
        val optionsLen = if (mssOption != null) 4 else 0
        val tcpHeaderLen = TCP_MIN_HEADER + optionsLen
        val tcpLen = tcpHeaderLen + payloadLength
        val packet = ByteArray(ipHeaderLen + tcpLen)

        writeIpHeader(packet, version, PROTOCOL_TCP, srcAddress, dstAddress, tcpLen)
        writeUInt16(packet, ipHeaderLen, srcPort)
        writeUInt16(packet, ipHeaderLen + 2, dstPort)
        writeUInt32(packet, ipHeaderLen + 4, seqNumber)
        writeUInt32(packet, ipHeaderLen + 8, ackNumber)
        packet[ipHeaderLen + 12] = ((tcpHeaderLen / 4) shl 4).toByte()
        packet[ipHeaderLen + 13] = (flags and BYTE_MASK).toByte()
        writeUInt16(packet, ipHeaderLen + 14, windowSize.coerceIn(0, SHORT_MASK))
        writeUInt16(packet, ipHeaderLen + 16, 0)
        writeUInt16(packet, ipHeaderLen + 18, 0)
        if (mssOption != null) {
            packet[ipHeaderLen + 20] = 2 // Kind = Maximum Segment Size
            packet[ipHeaderLen + 21] = 4 // Length = 4 bytes
            writeUInt16(packet, ipHeaderLen + 22, mssOption)
        }
        if (payloadLength > 0) {
            System.arraycopy(payload, 0, packet, ipHeaderLen + tcpHeaderLen, payloadLength)
        }

        val checksum =
            computeTransportChecksum(version, PROTOCOL_TCP, srcAddress, dstAddress, packet, ipHeaderLen, tcpLen)
        writeUInt16(packet, ipHeaderLen + 16, checksum)
        return packet
    }

    private fun writeIpHeader(
        packet: ByteArray,
        version: Int,
        protocol: Int,
        srcAddress: InetAddress,
        dstAddress: InetAddress,
        transportLen: Int
    ) {
        val srcBytes = srcAddress.address
        val dstBytes = dstAddress.address
        if (version == IP_VERSION_4) {
            packet[0] = 0x45.toByte()
            packet[1] = 0
            writeUInt16(packet, 2, IPV4_MIN_HEADER + transportLen)
            writeUInt16(packet, 4, 0)
            writeUInt16(packet, 6, 0x4000) // Don't Fragment
            packet[8] = DEFAULT_TTL.toByte()
            packet[9] = protocol.toByte()
            writeUInt16(packet, 10, 0)
            System.arraycopy(srcBytes, 0, packet, 12, 4)
            System.arraycopy(dstBytes, 0, packet, 16, 4)
            writeUInt16(packet, 10, internetChecksum(packet, 0, IPV4_MIN_HEADER))
        } else {
            packet[0] = 0x60.toByte()
            packet[1] = 0
            packet[2] = 0
            packet[3] = 0
            writeUInt16(packet, 4, transportLen)
            packet[6] = protocol.toByte()
            packet[7] = DEFAULT_TTL.toByte()
            System.arraycopy(srcBytes, 0, packet, 8, 16)
            System.arraycopy(dstBytes, 0, packet, 24, 16)
        }
    }

    internal fun computeTransportChecksum(
        version: Int,
        protocol: Int,
        srcAddress: InetAddress,
        dstAddress: InetAddress,
        packet: ByteArray,
        transportOffset: Int,
        transportLen: Int
    ): Int {
        var sum = 0L
        sum += sumBytes(srcAddress.address, 0, srcAddress.address.size)
        sum += sumBytes(dstAddress.address, 0, dstAddress.address.size)
        if (version == IP_VERSION_4) {
            sum += (protocol and BYTE_MASK).toLong()
            sum += (transportLen and SHORT_MASK).toLong()
        } else {
            sum += ((transportLen ushr WORD_SHIFT) and SHORT_MASK).toLong()
            sum += (transportLen and SHORT_MASK).toLong()
            sum += (protocol and BYTE_MASK).toLong()
        }
        sum += sumBytes(packet, transportOffset, transportLen)
        return foldChecksum(sum)
    }

    internal fun internetChecksum(buffer: ByteArray, offset: Int, length: Int): Int =
        foldChecksum(sumBytes(buffer, offset, length))

    private fun sumBytes(buffer: ByteArray, offset: Int, length: Int): Long {
        var sum = 0L
        var index = offset
        val end = offset + length
        while (index + 1 < end) {
            val word = ((buffer[index].toInt() and BYTE_MASK) shl BYTE_SHIFT) or
                (buffer[index + 1].toInt() and BYTE_MASK)
            sum += word.toLong()
            index += 2
        }
        if (index < end) {
            sum += ((buffer[index].toInt() and BYTE_MASK) shl BYTE_SHIFT).toLong()
        }
        return sum
    }

    private fun foldChecksum(initialSum: Long): Int {
        var sum = initialSum
        while ((sum ushr WORD_SHIFT) != 0L) {
            sum = (sum and SHORT_MASK.toLong()) + (sum ushr WORD_SHIFT)
        }
        return (sum.inv() and SHORT_MASK.toLong()).toInt()
    }

    private fun readUInt16(buffer: ByteArray, offset: Int): Int =
        ((buffer[offset].toInt() and BYTE_MASK) shl BYTE_SHIFT) or
            (buffer[offset + 1].toInt() and BYTE_MASK)

    private fun readUInt32(buffer: ByteArray, offset: Int): Long =
        ((buffer[offset].toLong() and BYTE_MASK.toLong()) shl 24) or
            ((buffer[offset + 1].toLong() and BYTE_MASK.toLong()) shl 16) or
            ((buffer[offset + 2].toLong() and BYTE_MASK.toLong()) shl 8) or
            (buffer[offset + 3].toLong() and BYTE_MASK.toLong())

    private fun writeUInt16(buffer: ByteArray, offset: Int, value: Int) {
        buffer[offset] = ((value ushr BYTE_SHIFT) and BYTE_MASK).toByte()
        buffer[offset + 1] = (value and BYTE_MASK).toByte()
    }

    private fun writeUInt32(buffer: ByteArray, offset: Int, value: Long) {
        buffer[offset] = ((value ushr 24) and BYTE_MASK.toLong()).toByte()
        buffer[offset + 1] = ((value ushr 16) and BYTE_MASK.toLong()).toByte()
        buffer[offset + 2] = ((value ushr 8) and BYTE_MASK.toLong()).toByte()
        buffer[offset + 3] = (value and BYTE_MASK.toLong()).toByte()
    }
}
