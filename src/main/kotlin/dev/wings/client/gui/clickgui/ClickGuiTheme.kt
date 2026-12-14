package dev.wings.client.gui.clickgui

// TODO: make the gui customizable instead of inheriting mio's gui
object ClickGuiTheme {
    const val PANEL_WIDTH = 99
    const val PANEL_HEADER = 14
    const val ROW_HEIGHT = 13
    const val SETTING_HEIGHT = 13
    const val PANEL_GAP = 3
    const val MARGIN_X = 10
    const val MARGIN_Y = 5
    const val BOTTOM_MARGIN = 5

    const val EXPANDER_WIDTH = 13

    val accent = 0xFFC794F4.toInt()

    val screenTint = 0x64200D30
    val screenGradient = 0x0FC794F4

    val panelBody = 0x1EC794F4
    val panelBorder = 0x6EC794F4
    val headerLine = 0x59C794F4
    val rowEnabled = 0x5AC794F4
    val rowLine = 0x59C794F4

    val settingFill = 0x36C794F4
    val settingHover = 0x14FFFFFF
    val settingLine = 0x3DC794F4

    val text = 0xFFE1E1E1.toInt()
    val textEnabled = 0xFFFFFFFF.toInt()
    val textHeader = 0xFFFFFFFF.toInt()
    val textMuted = 0xFFB8A6C9.toInt()

    val tooltipBackground = 0xE60A0A0A.toInt()
    val tooltipBorder = 0x66C794F4

    fun withAlpha(color: Int, alpha: Int): Int {
        return (color and 0x00FFFFFF) or ((alpha.coerceIn(0, 255)) shl 24)
    }
}
