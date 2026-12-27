package com.example.core.theme

enum class ThemeMode(val label: String, val storageKey: String) {
    LIGHT("Light", "light"),
    BEIGE("Beige", "beige"),
    DARK("Dark", "dark");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.storageKey == key } ?: LIGHT
    }
}
