package dev.wings.client.gui.components

import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor

abstract class GuiComponent {
    var x: Int = 0
        protected set
    var y: Int = 0
        protected set
    var width: Int = 0
        protected set

    abstract val height: Int

    open fun layout(x: Int, y: Int, width: Int) {
        this.x = x
        this.y = y
        this.width = width
    }

    open fun render(
        graphics: GuiGraphicsExtractor,
        font: Font,
        mouseX: Int,
        mouseY: Int
    ) = Unit

    open fun mouseClicked(mouseX: Int, mouseY: Int, action: ClickAction): Boolean = false

    open fun mouseDragged(mouseX: Int, mouseY: Int, action: ClickAction): Boolean = false

    open fun mouseReleased(mouseX: Int, mouseY: Int, action: ClickAction) = Unit

    fun isHovered(mouseX: Int, mouseY: Int): Boolean {
        return mouseX >= x && mouseX < x + width &&
            mouseY >= y && mouseY < y + height
    }

    protected fun baseTextY(font: Font): Int {
        return y + (height - font.lineHeight + 1) / 2
    }
}
