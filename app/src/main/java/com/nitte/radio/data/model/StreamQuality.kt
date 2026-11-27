package com.nitte.radio.data.model

enum class StreamQuality(val label: String, val bitrateKbps: Int) {
    LOW("Low (64 kbps)", 64),
    NORMAL("Normal (128 kbps)", 128),
    HIGH("High (256 kbps)", 256);

    companion object {
        fun fromName(name: String?): StreamQuality {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: NORMAL
        }
    }
}
