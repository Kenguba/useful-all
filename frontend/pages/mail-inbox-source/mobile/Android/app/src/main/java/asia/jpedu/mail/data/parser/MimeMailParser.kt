package asia.jpedu.mail.data.parser

import android.util.Base64
import asia.jpedu.mail.data.model.MailAttachment
import asia.jpedu.mail.data.model.MailItemDto
import asia.jpedu.mail.data.model.ParsedMail
import java.io.ByteArrayOutputStream
import java.nio.charset.Charset
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

object MimeMailParser {

    private val encodedWordRegex = Regex("""=\?([^?]+)\?([bBqQ])\?([^?]*)\?=""")
    private val htmlTagRegex = Regex("<[^>]+>")
    private val styleScriptRegex = Regex("""<(style|script)[^>]*>[\s\S]*?</\1>""", RegexOption.IGNORE_CASE)
    private val whitespaceRegex = Regex("""\s+""")
    private val base64CleanRegex = Regex("[^A-Za-z0-9+/=]")
    private val adjacentEncodedWordRegex = Regex("""\?=\s+=\?""")
    private val paramRegexCache = ConcurrentHashMap<String, Regex>()

    fun parse(dto: MailItemDto): ParsedMail {
        val raw = dto.raw.orEmpty()
        val (headers, body) = splitHeadersAndBody(raw)

        val rawFrom = decodeHeaderValue(headers["from"].orEmpty()).ifBlank { dto.source.orEmpty() }
        val (senderName, senderEmail) = splitAddress(rawFrom)
        val toHeader = decodeHeaderValue(headers["to"].orEmpty()).ifBlank { dto.address.orEmpty() }
        val ccHeader = decodeHeaderValue(headers["cc"].orEmpty())
        val subject = decodeHeaderValue(headers["subject"].orEmpty()).ifBlank { "(无主题)" }

        val contentType = headers["content-type"] ?: "text/plain; charset=utf-8"
        val transferEncoding = headers["content-transfer-encoding"].orEmpty()

        val textParts = mutableListOf<String>()
        val htmlParts = mutableListOf<String>()
        val attachments = mutableListOf<MailAttachment>()

        parseEntity(
            contentType = contentType,
            transferEncoding = transferEncoding,
            contentDisposition = headers["content-disposition"].orEmpty(),
            body = body,
            textParts = textParts,
            htmlParts = htmlParts,
            attachments = attachments
        )

        val htmlBody = htmlParts.joinToString("\n").takeIf { it.isNotBlank() }
        val textBody = textParts.joinToString("\n").ifBlank {
            htmlBody?.let { stripHtml(it) } ?: body.trim()
        }

        val snippetSource = textBody.ifBlank { htmlBody?.let { stripHtml(it) }.orEmpty() }
        val snippet = whitespaceRegex.replace(snippetSource, " ").trim().take(140)

        val createdRaw = dto.createdAt ?: headers["date"].orEmpty()
        val (shortDate, fullDate) = formatDatePair(createdRaw)

        return ParsedMail(
            id = dto.id,
            recipientAddress = dto.address.orEmpty(),
            senderName = senderName.ifBlank { senderEmail.ifBlank { "未知发件人" } },
            senderEmail = senderEmail.ifBlank { rawFrom },
            toHeader = toHeader,
            ccHeader = ccHeader,
            subject = subject,
            snippet = snippet.ifBlank { "(无正文预览)" },
            textBody = textBody,
            htmlBody = htmlBody,
            dateDisplay = shortDate,
            fullDateDisplay = fullDate,
            createdAtRaw = createdRaw,
            isUnread = dto.isUnread == 1,
            rawMime = raw,
            attachments = attachments,
            mailState = dto.mailState ?: 0
        )
    }

    private fun splitHeadersAndBody(raw: String): Pair<Map<String, String>, String> {
        val normalized = raw.replace("\r\n", "\n")
        val sepIndex = normalized.indexOf("\n\n")
        val headerBlock = if (sepIndex >= 0) normalized.substring(0, sepIndex) else normalized
        val body = if (sepIndex >= 0) normalized.substring(sepIndex + 2) else ""

        val headers = LinkedHashMap<String, String>()
        var lastKey: String? = null
        for (line in headerBlock.split("\n")) {
            if (line.isEmpty()) continue
            if ((line.startsWith(" ") || line.startsWith("\t")) && lastKey != null) {
                headers[lastKey] = (headers[lastKey] ?: "") + " " + line.trim()
            } else {
                val colon = line.indexOf(':')
                if (colon > 0) {
                    val key = line.substring(0, colon).trim().lowercase(Locale.ROOT)
                    val value = line.substring(colon + 1).trim()
                    headers[key] = value
                    lastKey = key
                }
            }
        }
        return headers to body
    }

    private fun parseEntity(
        contentType: String,
        transferEncoding: String,
        contentDisposition: String,
        body: String,
        textParts: MutableList<String>,
        htmlParts: MutableList<String>,
        attachments: MutableList<MailAttachment>
    ) {
        val mimeType = contentType.substringBefore(';').trim().lowercase(Locale.ROOT)
        if (mimeType.startsWith("multipart/")) {
            val boundary = extractParam(contentType, "boundary")
            if (!boundary.isNullOrBlank()) {
                val delimiter = "--$boundary"
                val sections = body.split(delimiter)
                for (i in 1 until sections.size) {
                    val part = sections[i]
                    if (part.startsWith("--")) break
                    val trimmedPart = part.removePrefix("\n")
                    val (partHeaders, partBody) = splitHeadersAndBody(trimmedPart)
                    val partType = partHeaders["content-type"] ?: "text/plain; charset=utf-8"
                    val partEnc = partHeaders["content-transfer-encoding"].orEmpty()
                    val partDisp = partHeaders["content-disposition"].orEmpty()
                    parseEntity(partType, partEnc, partDisp, partBody, textParts, htmlParts, attachments)
                }
                return
            }
        }

        val charsetName = extractParam(contentType, "charset") ?: "UTF-8"
        val charset = runCatching { Charset.forName(charsetName) }.getOrDefault(Charsets.UTF_8)
        val decodedBytes = decodeBodyBytes(body, transferEncoding)

        val dispositionFilename = extractParam(contentDisposition, "filename")
            ?: extractParam(contentType, "name")
        val isAttachment = contentDisposition.lowercase(Locale.ROOT).contains("attachment") ||
            (!dispositionFilename.isNullOrBlank() && mimeType != "text/plain" && mimeType != "text/html")

        if (isAttachment) {
            val name = decodeHeaderValue(dispositionFilename ?: "attachment.bin")
            attachments.add(
                MailAttachment(
                    filename = name,
                    mimeType = mimeType.ifBlank { "application/octet-stream" },
                    sizeBytes = decodedBytes.size,
                    data = decodedBytes
                )
            )
            return
        }

        val text = String(decodedBytes, charset)
        when {
            mimeType == "text/html" -> htmlParts.add(text)
            mimeType.startsWith("text/") || mimeType.isBlank() -> textParts.add(text)
        }
    }

    private fun decodeBodyBytes(body: String, encoding: String): ByteArray {
        return when (encoding.trim().lowercase(Locale.ROOT)) {
            "base64" -> {
                val cleaned = body.replace(base64CleanRegex, "")
                runCatching { Base64.decode(cleaned, Base64.DEFAULT) }
                    .getOrElse { body.toByteArray(Charsets.UTF_8) }
            }
            "quoted-printable" -> decodeQuotedPrintable(body)
            else -> body.toByteArray(Charsets.UTF_8)
        }
    }

    private fun decodeQuotedPrintable(input: String, underscoreAsSpace: Boolean = false): ByteArray {
        val out = ByteArrayOutputStream()
        var i = 0
        val len = input.length
        while (i < len) {
            val ch = input[i]
            when {
                ch == '=' && i + 1 < len && input[i + 1] == '\n' -> {
                    i += 2
                }
                ch == '=' && i + 2 < len -> {
                    val hex = input.substring(i + 1, i + 3)
                    val value = hex.toIntOrNull(16)
                    if (value != null) {
                        out.write(value)
                        i += 3
                    } else {
                        out.write(ch.code)
                        i += 1
                    }
                }
                underscoreAsSpace && ch == '_' -> {
                    out.write(' '.code)
                    i += 1
                }
                else -> {
                    out.write(ch.code and 0xFF)
                    i += 1
                }
            }
        }
        return out.toByteArray()
    }

    fun decodeHeaderValue(raw: String): String {
        if (!raw.contains("=?")) return raw.trim()
        // Collapse whitespace between adjacent RFC2047 encoded words
        val joined = raw.replace(adjacentEncodedWordRegex, "?==?")
        return encodedWordRegex.replace(joined) { match ->
            val charsetName = match.groupValues[1]
            val encoding = match.groupValues[2].uppercase(Locale.ROOT)
            val payload = match.groupValues[3]
            val charset = runCatching { Charset.forName(charsetName) }.getOrDefault(Charsets.UTF_8)
            val bytes = when (encoding) {
                "B" -> runCatching { Base64.decode(payload, Base64.DEFAULT) }.getOrNull()
                "Q" -> decodeQuotedPrintable(payload, underscoreAsSpace = true)
                else -> null
            }
            if (bytes != null) String(bytes, charset) else match.value
        }.trim()
    }

    private fun extractParam(header: String, key: String): String? {
        val regex = paramRegexCache.computeIfAbsent(key) { Regex("""(?:^|;)\s*$it\s*=\s*(?:"([^"]*)"|([^;\s]+))""", RegexOption.IGNORE_CASE) }
        val match = regex.find(header) ?: return null
        return (match.groupValues[1].ifBlank { match.groupValues[2] }).trim()
    }

    private fun splitAddress(raw: String): Pair<String, String> {
        val trimmed = raw.trim()
        val lt = trimmed.indexOf('<')
        val gt = trimmed.indexOf('>')
        return if (lt >= 0 && gt > lt) {
            val name = trimmed.substring(0, lt).trim().trim('"')
            val email = trimmed.substring(lt + 1, gt).trim()
            name to email
        } else {
            val local = trimmed.substringBefore('@')
            local to trimmed
        }
    }

    private fun stripHtml(html: String): String {
        val noScripts = styleScriptRegex.replace(html, " ")
        val noTags = htmlTagRegex.replace(noScripts, " ")
        return noTags
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
    }

    fun formatDatePair(raw: String): Pair<String, String> {
        if (raw.isBlank()) return "" to ""
        val instant = parseInstant(raw) ?: return raw.take(16) to raw
        val zone = ZoneId.systemDefault()
        val zdt = instant.atZone(zone)
        val today = LocalDate.now(zone)
        val short = when {
            zdt.toLocalDate() == today -> zdt.format(DateTimeFormatter.ofPattern("HH:mm"))
            zdt.year == today.year -> zdt.format(DateTimeFormatter.ofPattern("M月d日"))
            else -> zdt.format(DateTimeFormatter.ofPattern("yyyy/MM/dd"))
        }
        val full = zdt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        return short to full
    }

    private fun parseInstant(raw: String): Instant? {
        val cleaned = raw.trim()
        // ISO-8601
        runCatching { return Instant.parse(cleaned) }
        // SQLite UTC format: "2026-12-04 05:28:11"
        runCatching {
            val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            return ZonedDateTime.of(java.time.LocalDateTime.parse(cleaned, fmt), ZoneId.of("UTC")).toInstant()
        }
        // RFC 1123 email Date header
        runCatching {
            return ZonedDateTime.parse(cleaned, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant()
        }
        return null
    }
}
