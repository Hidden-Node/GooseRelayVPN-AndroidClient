package com.gooserelay.gooserelayvpn.util

import com.gooserelay.gooserelayvpn.data.local.ProfileEntity

object GooseRelayProtocol {
    const val PREFIX = "goose-relay://"

    fun parse(
        raw: String,
        decodeBase64: (String) -> String? = SubscriptionFetcher::androidDecodeBase64
    ): ProfileEntity? {
        val trimmed = raw.trim()
        if (!trimmed.startsWith(PREFIX, ignoreCase = true)) return null
        return try {
            val base64 = trimmed.substring(PREFIX.length).trim()
            val json = decodeBase64(base64) ?: return null
            ProfileJsonParser.parse(json)
        } catch (_: Exception) {
            null
        }
    }

    fun parseMultiple(
        raw: String,
        decodeBase64: (String) -> String? = SubscriptionFetcher::androidDecodeBase64
    ): List<ProfileEntity> {
        val normalized = raw.removePrefix("\uFEFF").trim()
        if (normalized.startsWith("{")) {
            ProfileJsonParser.parse(normalized)?.let { return listOf(it) }
        }
        val results = mutableListOf<ProfileEntity>()
        normalized.lineSequence().forEachIndexed { index, rawLine ->
            val line = rawLine.removePrefix("\uFEFF").trim()
            if (line.isBlank() ||
                line.startsWith("#") ||
                line.startsWith("//") ||
                line.startsWith(";")
            ) {
                return@forEachIndexed
            }
            val profile = parse(line, decodeBase64) ?: ProfileJsonParser.parse(line)
                ?: throw IllegalArgumentException("Line ${index + 1}: Invalid profile link")
            results.add(profile)
        }
        require(results.isNotEmpty()) { "Enter at least one profile link" }
        return results
    }
}
