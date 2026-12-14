package dev.wings.client.module

import com.mojang.blaze3d.platform.InputConstants
import dev.wings.client.module.setting.EnumSetting
import dev.wings.client.module.setting.KeybindSetting
import dev.wings.client.module.setting.Setting

enum class BindMode {
    TOGGLE,
    HOLD
}

 // class for every toggleable module.
abstract class Module(
    val name: String,
    val description: String,
    val category: ModuleTags,
    val toggleable: Boolean = true,
    showKeybind: Boolean = true
) {
    val keybind = KeybindSetting(
        name = "Bind",
        defaultValue = InputConstants.UNKNOWN.value,
        description = "Press this key to activate the module."
    )

    val bindMode = EnumSetting(
        name = "Mode",
        defaultValue = BindMode.TOGGLE,
        values = BindMode.entries,
        description = "Toggle: press to switch on or off. Hold: active only while the key is held."
    )

    private val registeredSettings = mutableListOf<Setting<*>>()
    private val changeListeners = mutableListOf<() -> Unit>()

    init {
        if (showKeybind) {
            registeredSettings += keybind
            registeredSettings += bindMode
        }
    }

    val settings: List<Setting<*>>
        get() = registeredSettings

    var enabled: Boolean = false
        private set

    protected fun <T : Setting<*>> setting(setting: T): T {
        registeredSettings += setting
        return setting
    }

    fun onChange(listener: () -> Unit) {
        changeListeners += listener
    }

    fun toggle() {
        setEnabled(!enabled)
    }

    fun setEnabled(value: Boolean) {
        if (enabled == value) {
            return
        }

        enabled = value
        if (value) {
            onEnable()
        } else {
            onDisable()
        }

        changeListeners.forEach { listener -> listener() }
    }

    open fun onEnable() = Unit

    open fun onDisable() = Unit

    open fun onTick() = Unit
}
