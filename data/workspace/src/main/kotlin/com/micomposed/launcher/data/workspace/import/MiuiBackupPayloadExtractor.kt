package com.micomposed.launcher.data.workspace.import

import java.io.ByteArrayInputStream
import java.io.File
import java.io.InputStream
import java.util.zip.GZIPInputStream
import java.util.zip.Inflater
import java.util.zip.ZipInputStream

/**
 * MIUI local backups (e.g. Systemlauncher(com.miui.home).bak) prefix a text header, then store
 * a compressed Android backup payload (often deflate + tar). Launcher DB lives under db/ in tar.
 */
internal object MiuiBackupPayloadExtractor {
    private val ANDROID_BACKUP_MARKER = "ANDROID BACKUP".toByteArray(Charsets.US_ASCII)

    fun extractLauncherDatabase(
        sourceBytes: ByteArray,
        workDir: File,
    ): File? {
        val payload = stripMiuiHeader(sourceBytes)
        val attempts =
            listOf(
                { extractFromTar(payload, workDir) },
                { extractFromTar(inflateRaw(payload), workDir) },
                { extractFromTar(gunzip(payload), workDir) },
                { extractFromZip(payload, workDir) },
            )
        for (attempt in attempts) {
            attempt()?.let { return it }
        }
        return scanEmbeddedSqliteDatabases(sourceBytes, workDir)
            ?: scanEmbeddedSqliteDatabases(payload, workDir)
    }

    fun stripMiuiHeader(bytes: ByteArray): ByteArray {
        val markerIndex = bytes.indexOfSlice(ANDROID_BACKUP_MARKER)
        if (markerIndex >= 0) {
            return skipTextLines(bytes, markerIndex, linesToSkip = 5)
        }
        return skipTextLines(bytes, 0, linesToSkip = 6)
    }

    private fun skipTextLines(
        bytes: ByteArray,
        start: Int,
        linesToSkip: Int,
    ): ByteArray {
        var pos = start
        var skipped = 0
        while (pos < bytes.size && skipped < linesToSkip) {
            while (pos < bytes.size && bytes[pos] != '\n'.code.toByte()) {
                pos++
            }
            if (pos < bytes.size) pos++
            skipped++
        }
        return if (pos < bytes.size) bytes.copyOfRange(pos, bytes.size) else bytes
    }

    private fun extractFromTar(
        bytes: ByteArray?,
        workDir: File,
    ): File? {
        if (bytes == null || bytes.isEmpty()) return null
        return runCatching {
            var best: File? = null
            UstarTarReader(ByteArrayInputStream(bytes)).forEachFile { path, content ->
                if (best != null) return@forEachFile
                val candidate =
                    when {
                        isLauncherDbPath(path) ->
                            LauncherDatabaseProbe.writeCandidate(content, workDir, path.hashCode().toString())
                        path.endsWith(".db", ignoreCase = true) ->
                            LauncherDatabaseProbe.writeCandidate(content, workDir, path.hashCode().toString())
                        else -> null
                    }
                if (candidate != null) best = candidate
            }
            best
        }.getOrNull()
    }

    private fun extractFromZip(
        bytes: ByteArray,
        workDir: File,
    ): File? =
        runCatching {
            ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory) {
                        val content = zip.readBytes()
                        if (entry.name.endsWith(".db", ignoreCase = true) || isLauncherDbPath(entry.name)) {
                            LauncherDatabaseProbe.writeCandidate(
                                content,
                                workDir,
                                entry.name.hashCode().toString(),
                            )?.let { return@runCatching it }
                        }
                    }
                    entry = zip.nextEntry
                }
            }
            null
        }.getOrNull()

    private fun inflateRaw(bytes: ByteArray): ByteArray? =
        runCatching {
            val inflater = Inflater(true)
            val output = ByteArray(bytes.size * 4)
            inflater.setInput(bytes)
            val count = inflater.inflate(output)
            inflater.end()
            output.copyOf(count)
        }.getOrNull()

    private fun gunzip(bytes: ByteArray): ByteArray? =
        runCatching {
            GZIPInputStream(ByteArrayInputStream(bytes)).use { it.readBytes() }
        }.getOrNull()

    private fun scanEmbeddedSqliteDatabases(
        bytes: ByteArray,
        workDir: File,
    ): File? {
        val magic =
            byteArrayOf(
                0x53,
                0x51,
                0x4c,
                0x69,
                0x74,
                0x65,
                0x20,
                0x66,
                0x6f,
                0x72,
                0x6d,
                0x61,
                0x74,
                0x20,
                0x33,
                0x00,
            )
        var index = 0
        var candidateIndex = 0
        while (index >= 0) {
            index = bytes.indexOfSlice(magic, index + 1)
            if (index < 0) break
            val next = bytes.indexOfSlice(magic, index + magic.size)
            val end =
                when {
                    next > index -> next
                    else -> minOf(index + 32 * 1024 * 1024, bytes.size)
                }
            val slice = bytes.copyOfRange(index, end)
            LauncherDatabaseProbe.writeCandidate(slice, workDir, "scan-${candidateIndex++}")?.let {
                return it
            }
        }
        return null
    }

    private fun isLauncherDbPath(path: String): Boolean {
        val normalized = path.replace('\\', '/').lowercase()
        return normalized.contains("/db/") &&
            (
                normalized.endsWith(".db") ||
                    normalized.contains("launcher") ||
                    normalized.contains("miui.home") ||
                    normalized.contains("globallauncher")
            )
    }
}

/** Minimal ustar reader for MIUI backup tar payloads. */
internal class UstarTarReader(
    private val input: InputStream,
) {
    fun forEachFile(block: (path: String, content: ByteArray) -> Unit) {
        while (true) {
            val header = readBlock() ?: return
            if (header.all { it == 0.toByte() }) return
            val name = parseName(header)
            val size = parseOctal(header, 124, 12)
            val content = if (size > 0) input.readNBytes(size.toInt()) else ByteArray(0)
            val remainder = (512 - (size % 512)) % 512
            if (remainder > 0) input.skip(remainder.toLong())
            block(name, content)
        }
    }

    private fun readBlock(): ByteArray? {
        val block = input.readNBytes(512)
        return if (block.isEmpty()) null else block
    }

    private fun parseName(header: ByteArray): String {
        val prefix = header.copyOfRange(345, 500).decodeNullTerminated()
        val name = header.copyOfRange(0, 100).decodeNullTerminated()
        return (prefix + name).trim('/')
    }

    private fun parseOctal(
        header: ByteArray,
        offset: Int,
        length: Int,
    ): Long {
        val text = header.copyOfRange(offset, offset + length).decodeNullTerminated()
        return text.trim().toLongOrNull(8) ?: 0L
    }

    private fun ByteArray.decodeNullTerminated(): String {
        val end = indexOfFirst { it == 0.toByte() }.let { if (it < 0) size else it }
        return String(copyOfRange(0, end), Charsets.UTF_8)
    }
}

private fun ByteArray.indexOfSlice(
    needle: ByteArray,
    startIndex: Int = 0,
): Int {
    if (needle.isEmpty() || startIndex < 0 || startIndex >= size) return -1
    outer@ for (i in startIndex..size - needle.size) {
        for (j in needle.indices) {
            if (this[i + j] != needle[j]) continue@outer
        }
        return i
    }
    return -1
}
