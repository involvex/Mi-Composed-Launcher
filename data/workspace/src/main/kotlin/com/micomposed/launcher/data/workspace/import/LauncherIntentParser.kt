package com.micomposed.launcher.data.workspace.import

internal object LauncherIntentParser {
    private val componentPattern =
        Regex(
            pattern = """component=([^;/]+)/([^;]+)""",
            option = RegexOption.IGNORE_CASE,
        )

    fun parseComponent(intent: String?): Pair<String, String>? {
        if (intent.isNullOrBlank()) return null
        val match = componentPattern.find(intent) ?: return null
        val packageName = match.groupValues[1].trim()
        var className = match.groupValues[2].trim()
        if (className.endsWith(";end", ignoreCase = true)) {
            className = className.removeSuffix(";end")
        }
        if (className.startsWith(".")) {
            className = packageName + className
        }
        return packageName to className
    }
}
