package app.gamenative.ui.screen.wow

import java.io.File

/** Small addons that ship inside the launcher instead of being downloaded. */
object BundledAddons {
    /**
     * A launcher-made addon; its Lua lives in resources/bundled_addons/<folder>.lua, after the shared
     * SharedForeverTweaks.lua (settings pages, slash commands and the minimap button). Settings are saved in
     * <folder>DB.
     */
    private data class Addon(val folder: String, val title: String, val notes: String)

    const val HIDE_BUFF_POPUP = "HideBuffPopup"
    const val COMPACT_CHAT = "CompactChat"
    const val COMPACT_QUESTS = "CompactQuests"
    const val BUFF_REMINDER = "BuffReminder"
    const val COMPACT_MINIMAP = "CompactMinimap"
    const val RESTED_XP = "RestedXP"
    const val TOTEM_BAR = "TotemBar"

    private val ADDONS = listOf(
        Addon(HIDE_BUFF_POPUP, "Hide Buff Popup", "Hides the gamepad buff popup (BuffFrameTooltip)"),
        Addon(COMPACT_CHAT, "Compact Chat", "Short channel tags, short system lines, class colors, chat into the corners"),
        Addon(COMPACT_QUESTS, "Compact Quests", "Blizzard's quest tracker, smaller and without the header space"),
        Addon(COMPACT_MINIMAP, "Compact Minimap", "Lets the minimap and zone bar go right into a screen corner"),
        Addon(RESTED_XP, "Rested XP", "A small movable label with your stored rested XP in percent"),
        Addon(BUFF_REMINDER, "Buff Reminder", "Shows an icon above your character when Battle Shout or Lightning Shield is missing"),
        Addon(TOTEM_BAR, "Totem Bar", "Keeps Blizzard's Totem Bar (Call of the Elements) on screen with the Gamepad UI"),
    )

    /** Files of the bundled addon [folder], keyed by file name, for a client of [interfaceNumber]. */
    fun files(folder: String, interfaceNumber: String?): Map<String, String> {
        val addon = ADDONS.firstOrNull { it.folder == folder } ?: error("No bundled addon $folder")
        // Not "_Shared": the Android build drops resource files whose names start with "_".
        val lua = resource("SharedForeverTweaks") + resource(folder)
        return mapOf(
            "$folder.toc" to buildString {
                interfaceNumber?.let { append("## Interface: $it\n") }
                append("## Title: ${addon.title}\n")
                append("## Notes: ${addon.notes}\n")
                append("## SavedVariables: ${folder}DB\n")
                append("\n$folder.lua\n")
            },
            "$folder.lua" to lua,
        )
    }

    private fun resource(name: String): String =
        BundledAddons::class.java.getResourceAsStream("/bundled_addons/$name.lua")
            ?.use { it.readBytes().decodeToString() }
            ?: error("Missing bundled_addons/$name.lua")

    /** "1.60.1.70374" -> "16001", the ## Interface number the client expects. */
    internal fun interfaceNumber(version: String?): String? {
        val parts = version?.split('.')?.take(3)?.map { it.toIntOrNull() ?: return null } ?: return null
        if (parts.size < 3) return null
        return (parts[0] * 10000 + parts[1] * 100 + parts[2]).toString()
    }

    fun interfaceNumberOf(gameRoot: File): String? =
        interfaceNumber(WowClientDownloader.readBuildInfo(File(gameRoot, WowClientDownloader.BUILD_INFO))?.get("Version"))
}
