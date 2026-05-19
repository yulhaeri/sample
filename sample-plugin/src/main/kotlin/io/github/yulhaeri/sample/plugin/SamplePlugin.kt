package io.github.yulhaeri.sample.plugin

import dev.jorel.commandapi.CommandAPICommand
import dev.jorel.commandapi.executors.CommandExecutor
import io.github.yulhaeri.sample.Sample
import org.bukkit.plugin.java.JavaPlugin

@Suppress("unused")
class SamplePlugin : JavaPlugin() {
    override fun onEnable() {
        CommandAPICommand("ping")
            .executes(CommandExecutor { _, _ ->
                Sample.ping()
            })
            .register()
    }

    override fun onDisable() {
    }
}
