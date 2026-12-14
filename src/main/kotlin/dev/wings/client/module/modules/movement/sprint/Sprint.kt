package dev.wings.client.module.modules.movement

import dev.wings.client.module.Module
import dev.wings.client.module.ModuleTags
import dev.wings.client.module.setting.BooleanSetting
import net.minecraft.client.Minecraft

object Sprint : Module(
    name = "Auto Sprint",
    description = "Sprints automatically while moving forward.",
    category = ModuleTags.MOVEMENT
) {
    val requireForward = setting(
        BooleanSetting(
            "Require Forward",
            true,
            "Only sprint while a forward movement key is held."
        )
    )

    val pauseWhileSneaking = setting(
        BooleanSetting(
            "Pause Sneaking",
            true,
            "Stop sprinting while the sneak key is held."
        )
    )

    val pauseWhileUsingItem = setting(
        BooleanSetting(
            "Pause Using Item",
            true,
            "Stop sprinting while eating, drinking, or blocking."
        )
    )

    override fun onTick() {
        val player = Minecraft.getInstance().player ?: return
        if (pauseWhileSneaking.value && player.isShiftKeyDown) return
        if (pauseWhileUsingItem.value && player.isUsingItem) return
        if (requireForward.value && !player.input.hasForwardImpulse()) return
        player.isSprinting = true
    }
}
