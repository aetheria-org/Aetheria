package io.hamlook.aetheria.features.hoppity

import io.hamlook.aetheria.core.features.hoppity.HoppityConfig
import io.hamlook.aetheria.core.moulconfig.editors.ChromaColour
import io.hamlook.aetheria.features.hoppity.data.HoppityEggType
import io.hamlook.aetheria.init.RegisterEvents
import io.hamlook.aetheria.utils.ColorUtils
import io.hamlook.aetheria.utils.ContainerUtils
import io.hamlook.aetheria.utils.item.ItemUtils
import io.hamlook.aetheria.utils.compat.isEmptyCompat
import io.hamlook.aetheria.utils.render.HighlightUtils

@RegisterEvents
object HoppityHighlight {

    init {
        HighlightUtils.registerHighlighter { gui, slot ->
            val config = HoppityConfig.get() ?: return@registerHighlighter null
            if (!config.enabled || !config.highlight.enabled) return@registerHighlighter null

            val container = ContainerUtils.getOpenChest(gui) ?: return@registerHighlighter null
            val title = ContainerUtils.getTitle(container) ?: return@registerHighlighter null
            val knownTitle = title.contains("Hoppity") || HoppityEggType.fromChatName(title) != null
            if (!knownTitle) return@registerHighlighter null

            val stack = slot.stack ?: return@registerHighlighter null
            if (isEmptyCompat(stack)) return@registerHighlighter null
            if (!ColorUtils.stripColor(ItemUtils.getDisplayName(stack)).contains("NEW RABBIT!")) {
                return@registerHighlighter null
            }
            ChromaColour.specialToChromaRGB(config.highlight.color)
        }
    }
}
