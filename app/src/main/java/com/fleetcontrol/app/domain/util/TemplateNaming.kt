package com.fleetcontrol.app.domain.util

object TemplateNaming {

    fun resolve(userInput: String?, prefix: String, existingNames: Collection<String>): String {
        val trimmed = userInput?.trim()
        return if (trimmed.isNullOrEmpty()) nextName(prefix, existingNames) else trimmed
    }

    fun nextName(prefix: String, existingNames: Collection<String>): String {
        val pattern = Regex("^" + Regex.escape(prefix) + "\\s+(\\d+)$")
        val maxNumber = existingNames
            .mapNotNull { pattern.matchEntire(it.trim())?.groupValues?.get(1)?.toIntOrNull() }
            .maxOrNull() ?: 0
        return "$prefix ${maxNumber + 1}"
    }
}
