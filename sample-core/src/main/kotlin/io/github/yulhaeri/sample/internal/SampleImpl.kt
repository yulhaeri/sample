package io.github.yulhaeri.sample.internal

import io.github.yulhaeri.sample.Sample
import org.bukkit.Bukkit

@Suppress("unused")
class SampleImpl : Sample {
    @Suppress("UnstableApiUsage")
    override fun ping() {
        Bukkit.getLogger().info("pong")
    }
}