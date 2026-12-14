package dev.wings.client.module

import dev.wings.client.config.ModuleConfig
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents

object ModuleManager {
    private var initialized = false

    fun initialize() {
        if (initialized) {
            return
        }

        initialized = true
        ModuleRegistery.initialize()
        ModuleConfig.initialize()

        ClientTickEvents.END_CLIENT_TICK.register {
            ModuleRegistery.all().forEach { module ->
                if (module.enabled) {
                    module.onTick()
                }
            }
        }
    }
}
