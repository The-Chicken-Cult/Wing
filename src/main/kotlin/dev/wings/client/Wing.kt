package dev.wings.client

import dev.wings.client.bootstrap.ClientInitializer
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.loader.api.FabricLoader
import org.slf4j.Logger
import org.slf4j.LoggerFactory

object Wing : ClientModInitializer {
    const val MOD_ID = "wing"
    const val NAME = "Wing"

    val version: String = FabricLoader.getInstance()
        .getModContainer(MOD_ID)
        .orElseThrow { IllegalStateException("$NAME mod metadata is missing") }
        .metadata
        .version
        .friendlyString

    val logger: Logger = LoggerFactory.getLogger(NAME)

    private val initializer = ClientInitializer()

    override fun onInitializeClient() {
        initializer.initialize()
    }
}
