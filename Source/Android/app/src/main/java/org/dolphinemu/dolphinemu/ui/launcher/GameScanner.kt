// SPDX-License-Identifier: GPL-2.0-or-later

package org.dolphinemu.dolphinemu.ui.launcher

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import java.util.ArrayDeque
import java.util.Locale

data class Game(
    val uri: Uri,
    val fileName: String,
    val displayName: String,
    val gameId: String?,
    val internalTitle: String?,
    val size: Long
)

/**
 * Finds Wii/GameCube disc images inside a folder tree chosen with the Storage Access Framework.
 * Nothing is copied: the game keeps being read directly from the selected folder.
 */
class GameScanner(private val context: Context) {
    fun scan(treeUri: Uri): List<Game> {
        val root = DocumentFile.fromTreeUri(context, treeUri) ?: return emptyList()

        val games = ArrayList<Game>()
        val queue = ArrayDeque<DocumentFile>()
        queue.add(root)

        var visited = 0
        while (queue.isNotEmpty() && visited < MAX_ENTRIES && games.size < MAX_GAMES) {
            val directory = queue.removeFirst()
            val children = try {
                directory.listFiles()
            } catch (_: Exception) {
                emptyArray()
            }

            for (child in children) {
                visited++
                val name = child.name ?: continue

                if (child.isDirectory) {
                    if (!name.startsWith(".") && !name.equals("Android", ignoreCase = true))
                        queue.add(child)
                } else if (isGameFile(name)) {
                    games.add(buildGame(child, name))
                }

                if (visited >= MAX_ENTRIES || games.size >= MAX_GAMES)
                    break
            }
        }

        games.sortBy { it.displayName.lowercase(Locale.ROOT) }
        return games
    }

    private fun buildGame(document: DocumentFile, fileName: String): Game {
        val header = try {
            readDiscHeader(document.uri)
        } catch (_: Exception) {
            null
        }

        val friendlyName = friendlyName(fileName)
        val fallbackTitle = header?.internalTitle?.takeIf { it.isNotBlank() }
        val displayName = friendlyName.ifBlank { fallbackTitle ?: fileName }

        return Game(
            uri = document.uri,
            fileName = fileName,
            displayName = displayName,
            gameId = header?.gameId?.takeIf { isValidGameId(it) },
            internalTitle = fallbackTitle,
            size = document.length()
        )
    }

    private data class DiscHeader(val gameId: String?, val internalTitle: String?)

    /**
     * Both plain ISO files and RVZ files contain the Wii disc header. Rather than assuming a
     * fixed offset (the RVZ header is larger), locate the disc magic and derive the fields from
     * it: game id is 0x18 bytes before the magic and the internal title starts 8 bytes after it.
     */
    private fun readDiscHeader(uri: Uri): DiscHeader? {
        val stream = context.contentResolver.openInputStream(uri) ?: return null
        stream.use { input ->
            val buffer = ByteArray(HEADER_READ_SIZE)
            var length = 0
            while (length < buffer.size) {
                val read = input.read(buffer, length, buffer.size - length)
                if (read <= 0) break
                length += read
            }

            val magicIndex = findMagic(buffer, length)
            if (magicIndex < GAME_ID_OFFSET_FROM_MAGIC) return null

            val gameId = readAscii(buffer, magicIndex - GAME_ID_OFFSET_FROM_MAGIC, 6)
            val titleStart = magicIndex + TITLE_OFFSET_FROM_MAGIC
            val title = readCString(buffer, titleStart, TITLE_MAX_LENGTH)

            return DiscHeader(gameId, title)
        }
    }

    private fun findMagic(data: ByteArray, length: Int): Int {
        if (length < 4) return -1
        var index = 0
        while (index <= length - 4) {
            if (data[index] == MAGIC[0] &&
                data[index + 1] == MAGIC[1] &&
                data[index + 2] == MAGIC[2] &&
                data[index + 3] == MAGIC[3]
            ) {
                return index
            }
            index++
        }
        return -1
    }

    private fun readAscii(data: ByteArray, offset: Int, length: Int): String {
        val builder = StringBuilder(length)
        for (i in offset until minOf(offset + length, data.size)) {
            val value = data[i].toInt() and 0xFF
            builder.append(if (value in 0x20..0x7E) value.toChar() else ' ')
        }
        return builder.toString().trim()
    }

    private fun readCString(data: ByteArray, offset: Int, maxLength: Int): String {
        val builder = StringBuilder()
        for (i in offset until minOf(offset + maxLength, data.size)) {
            val value = data[i].toInt() and 0xFF
            if (value == 0) break
            if (value in 0x20..0x7E) builder.append(value.toChar())
        }
        return builder.toString().trim()
    }

    private fun isValidGameId(gameId: String): Boolean =
        gameId.length == 6 && gameId.all { it.isLetterOrDigit() }

    private fun isGameFile(name: String): Boolean {
        val extension = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
        return extension in SUPPORTED_EXTENSIONS
    }

    companion object {
        private const val MAX_ENTRIES = 20_000
        private const val MAX_GAMES = 50
        private const val HEADER_READ_SIZE = 64 * 1024
        private const val GAME_ID_OFFSET_FROM_MAGIC = 0x18
        private const val TITLE_OFFSET_FROM_MAGIC = 0x08
        private const val TITLE_MAX_LENGTH = 96

        private val MAGIC = byteArrayOf(0x5D, 0x1C, 0x9E.toByte(), 0xA3.toByte())
        private val SUPPORTED_EXTENSIONS = setOf("rvz", "iso", "wbfs", "gcm")
        private val LANGUAGE_TAG = Regex(
            "\\s*\\((?:En|Fr|De|Es|It|Nl|Da|Pt|Ru|Ja|Ko|Zh|Sv|No|Fi|Pl|Cs|Hu|El|Tr)" +
                "(?:,[A-Za-z]{2})*\\)",
            RegexOption.IGNORE_CASE
        )
        private val REGION_TAG = Regex(
            "\\s*\\((?:USA|Europe|Japan|Korea|Australia|Germany|France|Spain|Italy|" +
                "Netherlands|Brazil|World|Taiwan|China)\\)",
            RegexOption.IGNORE_CASE
        )
        private val MULTIPLE_SPACES = Regex("\\s{2,}")

        fun friendlyName(fileName: String): String {
            var name = fileName.substringBeforeLast('.')
            name = name.replace('_', ' ')
            name = LANGUAGE_TAG.replace(name, "")
            name = REGION_TAG.replace(name, "")
            name = MULTIPLE_SPACES.replace(name, " ").trim()
            return name
        }

        fun formatSize(bytes: Long): String {
            if (bytes <= 0) return "—"
            return if (bytes >= 1_000_000_000L) {
                String.format(Locale.getDefault(), "%.2f GB", bytes / 1_000_000_000.0)
            } else {
                String.format(Locale.getDefault(), "%.0f MB", bytes / 1_000_000.0)
            }
        }
    }
}
