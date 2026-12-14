package dev.wings.client.gui.clickgui

import dev.wings.client.gui.ClickGuiManager
import dev.wings.client.gui.ClickGuiSettings
import dev.wings.client.gui.components.ClickAction
import dev.wings.client.gui.components.KeybindComponent
import dev.wings.client.module.ModuleRegistery
import dev.wings.client.module.ModuleTags
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component

class ClickGuiScreen : Screen(Component.literal("Wing ClickGUI")) {
    private val panels = mutableListOf<CategoryPanel>()

    private var mouseX = 0
    private var mouseY = 0
    private var draggedPanel: CategoryPanel? = null
    private var dragOffsetX = 0
    private var dragOffsetY = 0

    override fun init() {
        super.init()
        ModuleRegistery.initialize()

        panels.clear()
        ModuleRegistery.populatedTags().forEach { tag ->
            panels += CategoryPanel(tag, ModuleRegistery.modules(tag), expandedModules)
        }

        if (width != lastWidth || height != lastHeight) {
            savedPositions.clear()
            lastWidth = width
            lastHeight = height
        }

        if (savedPositions.isEmpty() || savedPositions.keys != panels.map { it.tag }.toSet()) {
            layoutDefault()
        } else {
            panels.forEach { panel ->
                savedPositions[panel.tag]?.let { position ->
                    panel.x = position.x
                    panel.y = position.y
                }
            }
            layoutPanels()
            clampPanels()
        }

        savePositions()
    }
    // Panorama in the title screen
    override fun extractBackground(graphics: GuiGraphicsExtractor) {
        if (minecraft.level == null) {
            extractPanorama(graphics)
        }
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor) {
        graphics.fill(0, 0, width, height, ClickGuiTheme.screenTint)
        graphics.fillGradient(
            0,
            0,
            width,
            height,
            ClickGuiTheme.withAlpha(ClickGuiTheme.accent, 0),
            ClickGuiTheme.screenGradient
        )

        panels.forEach { panel ->
            panel.render(graphics, font, mouseX, mouseY, height)
        }
        renderTooltip(graphics)
    }

    override fun mouseMoved(x: Double, y: Double) {
        mouseX = x.toInt()
        mouseY = y.toInt()
    }

    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
        mouseX = event.x().toInt()
        mouseY = event.y().toInt()
        layoutPanels()

        val panel = panelAt(mouseX, mouseY) ?: return super.mouseClicked(event, doubleClick)
        bringToFront(panel)

        if (panel.isHeader(mouseX, mouseY)) {
            if (panel.isCollapseButton(mouseX, mouseY)) {
                if (event.isLeftMouse()) {
                    panel.collapseExpanded()
                    layoutPanels()
                }
                return true
            }

            if (event.isLeftMouse()) {
                draggedPanel = panel
                dragOffsetX = mouseX - panel.x
                dragOffsetY = mouseY - panel.y
                setDragging(true)
            }
            return true
        }

        if (panel.mouseClicked(mouseX, mouseY, event.clickAction())) {
            layoutPanels()
        }
        return true
    }

    override fun mouseDragged(event: MouseButtonEvent, dragX: Double, dragY: Double): Boolean {
        mouseX = event.x().toInt()
        mouseY = event.y().toInt()

        val panel = draggedPanel
        if (panel != null) {
            if (!event.isLeftMouse()) {
                return false
            }

            panel.x = (event.x().toInt() - dragOffsetX)
                .coerceIn(0, maxOf(0, width - panel.width))
            panel.y = (event.y().toInt() - dragOffsetY)
            panel.layout(height)
            panel.y = panel.y.coerceIn(0, maxOf(0, height - panel.height))
            return true
        }

        val handled = panels.any { candidate ->
            candidate.mouseDragged(mouseX, mouseY, event.clickAction())
        }
        return handled || super.mouseDragged(event, dragX, dragY)
    }

    override fun mouseReleased(event: MouseButtonEvent): Boolean {
        val panel = draggedPanel
        if (panel != null) {
            draggedPanel = null
            setDragging(false)
            savePositions()
            return true
        }

        var handled = false
        panels.forEach { candidate ->
            candidate.mouseReleased(event.x().toInt(), event.y().toInt(), event.clickAction())
            handled = true
        }
        return handled || super.mouseReleased(event)
    }

    override fun mouseScrolled(mouseX: Double, mouseY: Double, horizontal: Double, vertical: Double): Boolean {
        this.mouseX = mouseX.toInt()
        this.mouseY = mouseY.toInt()
        layoutPanels()

        val panel = panelAt(this.mouseX, this.mouseY) ?: return false
        if (panel.maxScroll() <= 0) {
            return false
        }

        val amount = (vertical * 20.0).toInt()
        panel.scroll = (panel.scroll - amount).coerceIn(0, panel.maxScroll())
        panel.layout(height)
        return true
    }

    override fun keyPressed(event: KeyEvent): Boolean {
        if (KeybindComponent.isCapturing()) {
            if (event.isEscape) {
                KeybindComponent.cancelActive()
            } else {
                KeybindComponent.capture(event.key())
            }
            return true
        }

        if (event.isEscape || ClickGuiManager.matchesToggleKey(event)) {
            if (ClickGuiManager.matchesToggleKey(event)) {
                ClickGuiManager.consumeToggleKey()
            }
            onClose()
            return true
        }

        return super.keyPressed(event)
    }

    override fun isPauseScreen(): Boolean = false

    override fun removed() {
        KeybindComponent.cancelActive()
        savePositions()
        super.removed()
    }

    private fun panelAt(x: Int, y: Int): CategoryPanel? {
        return panels.asReversed().firstOrNull { it.contains(x, y) }
    }

    private fun bringToFront(panel: CategoryPanel) {
        if (panels.remove(panel)) {
            panels.add(panel)
        }
    }

    private fun renderTooltip(graphics: GuiGraphicsExtractor) {
        if (!ClickGuiSettings.tooltips.value || draggedPanel != null) {
            return
        }

        val panel = panelAt(mouseX, mouseY) ?: return
        val tooltip = panel.tooltipAt(mouseX, mouseY) ?: return

        val maxTextWidth = minOf(170, maxOf(40, width - 24))
        val lines = buildList {
            wrapTooltip(tooltip.title, maxTextWidth).forEach { line ->
                add(line to ClickGuiTheme.textHeader)
            }
            wrapTooltip(tooltip.description, maxTextWidth).forEach { line ->
                add(line to ClickGuiTheme.textMuted)
            }
        }
        if (lines.isEmpty()) {
            return
        }

        val lineStep = font.lineHeight + 1
        val tooltipWidth = (lines.maxOf { font.width(it.first) } + 14)
            .coerceAtMost(maxOf(40, width - 8))
        val tooltipHeight = 7 + lines.size * lineStep

        var x = mouseX + 10
        var y = mouseY + 12
        x = x.coerceIn(4, maxOf(4, width - tooltipWidth - 4))
        y = y.coerceIn(4, maxOf(4, height - tooltipHeight - 4))

        graphics.fill(
            x - 1,
            y - 1,
            x + tooltipWidth + 1,
            y + tooltipHeight + 1,
            ClickGuiTheme.tooltipBorder
        )
        graphics.fill(x, y, x + tooltipWidth, y + tooltipHeight, ClickGuiTheme.tooltipBackground)

        lines.forEachIndexed { index, (text, color) ->
            graphics.text(
                font,
                text,
                x + 7,
                y + 4 + index * lineStep,
                color,
                true
            )
        }
    }

    private fun wrapTooltip(text: String, maxWidth: Int): List<String> {
        if (text.isBlank()) {
            return emptyList()
        }

        return font.splitIgnoringLanguage(Component.literal(text), maxWidth)
            .map { line -> line.getString(Int.MAX_VALUE) }
            .filter { line -> line.isNotEmpty() }
    }

    private fun layoutDefault() {
        if (panels.isEmpty()) {
            return
        }

        var x = ClickGuiTheme.MARGIN_X
        var y = ClickGuiTheme.MARGIN_Y
        var rowHeight = 0

        panels.forEach { panel ->
            if (x > ClickGuiTheme.MARGIN_X && x + panel.width > width - ClickGuiTheme.MARGIN_X) {
                x = ClickGuiTheme.MARGIN_X
                y += rowHeight + ClickGuiTheme.PANEL_GAP
                rowHeight = 0
            }

            panel.x = x
            panel.y = y
            panel.layout(height)
            rowHeight = maxOf(rowHeight, panel.height)
            x += panel.width + ClickGuiTheme.PANEL_GAP
        }

        clampPanels()
        savePositions()
    }

    private fun layoutPanels() {
        panels.forEach { panel -> panel.layout(height) }
    }

    private fun clampPanels() {
        panels.forEach { panel ->
            panel.x = panel.x.coerceIn(0, maxOf(0, width - panel.width))
            panel.layout(height)
            panel.y = panel.y.coerceIn(0, maxOf(0, height - panel.height))
            panel.layout(height)
        }
    }

    private fun savePositions() {
        panels.forEach { panel ->
            savedPositions[panel.tag] = PanelPosition(panel.x, panel.y)
        }
    }

    private fun MouseButtonEvent.clickAction(): ClickAction {
        return when {
            isLeftMouse() -> ClickAction.LEFT
            isRightMouse() -> ClickAction.RIGHT
            isMiddleMouse() -> ClickAction.MIDDLE
            else -> ClickAction.OTHER
        }
    }

    private data class PanelPosition(val x: Int, val y: Int)

    private companion object {
        val savedPositions = mutableMapOf<ModuleTags, PanelPosition>()
        val expandedModules = mutableSetOf<dev.wings.client.module.Module>()
        var lastWidth = -1
        var lastHeight = -1
    }
}
