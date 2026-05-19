package io.github.yulhaeri.sample.util.data

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.decodeFromByteArray
import kotlinx.serialization.encodeToByteArray
import kotlinx.serialization.protobuf.ProtoBuf
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.NamespacedKey
import org.bukkit.block.Block
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataAdapterContext
import org.bukkit.persistence.PersistentDataType
import org.bukkit.util.Vector
import java.nio.ByteBuffer
import java.util.UUID

@Suppress("unused")
abstract class PersistentDataKeychain {
    @OptIn(ExperimentalSerializationApi::class)
    private companion object {
        val protoBuf = ProtoBuf
    }

    protected fun <T, Z> cast(
        name: String,
        type: PersistentDataType<T, Z>
    ): PersistentDataKey<T, Z> {
        return PersistentDataKey(
            NamespacedKey(PersistentDataSupport.plugin, name),
            type
        )
    }

    protected inline fun <reified T> primitive(
        name: String
    ): PersistentDataKey<T, T> {
        return cast(
            name,
            PersistentDataSupport.primitiveTypeOf(T::class.java)
                ?: error("Unsupported primitive type: ${T::class.qualifiedName}")
        )
    }

    @OptIn(ExperimentalSerializationApi::class)
    private inline fun <reified Z> complex(
        name: String
    ): PersistentDataKey<ByteArray, Z> {
        return cast(name, object : PersistentDataType<ByteArray, Z> {
            override fun getPrimitiveType(): Class<ByteArray> {
                return ByteArray::class.java
            }

            override fun getComplexType(): Class<Z> {
                return Z::class.java
            }

            override fun toPrimitive(
                complex: Z & Any,
                context: PersistentDataAdapterContext
            ): ByteArray {
                return protoBuf.encodeToByteArray(complex)
            }

            override fun fromPrimitive(
                primitive: ByteArray,
                context: PersistentDataAdapterContext
            ): Z & Any {
                return protoBuf.decodeFromByteArray(primitive)
            }
        })
    }

    protected inline fun <reified T, reified Z> complex(
        name: String,
        crossinline toPrimitive: (Z & Any) -> T & Any,
        crossinline fromPrimitive: (T & Any) -> Z & Any
    ): PersistentDataKey<T, Z> {
        return cast(name, object : PersistentDataType<T, Z> {
            override fun getPrimitiveType(): Class<T> {
                return T::class.java
            }

            override fun getComplexType(): Class<Z> {
                return Z::class.java
            }

            override fun toPrimitive(
                complex: Z & Any,
                context: PersistentDataAdapterContext
            ): T & Any {
                return toPrimitive(complex)
            }

            override fun fromPrimitive(
                primitive: T & Any,
                context: PersistentDataAdapterContext
            ): Z & Any {
                return fromPrimitive(primitive)
            }
        })
    }

    protected inline fun <reified T : Enum<T>> enum(
        name: String
    ): PersistentDataKey<String, T> {
        val enumClass = T::class.java

        return complex(
            name,
            { it.name },
            { java.lang.Enum.valueOf(enumClass, it) }
        )
    }

    protected fun uuid(
        name: String
    ): PersistentDataKey<ByteArray, UUID> {
        return complex(
            name,
            {
                ByteBuffer.allocate(16).apply {
                    putLong(it.mostSignificantBits)
                    putLong(it.leastSignificantBits)
                }.array()
            },
            {
                ByteBuffer.wrap(it).run {
                    UUID(long, long)
                }
            }
        )
    }

    protected fun block(
        name: String
    ): PersistentDataKey<ByteArray, Block> {
        return complex(
            name,
            {
                ByteBuffer.allocate(28).apply {
                    val worldUUID = it.world.uid
                    putLong(worldUUID.mostSignificantBits)
                    putLong(worldUUID.leastSignificantBits)
                    putInt(it.x)
                    putInt(it.y)
                    putInt(it.z)
                }.array()
            },
            {
                ByteBuffer.wrap(it).run {
                    val worldUUID = UUID(long, long)
                    val world = Bukkit.getWorld(worldUUID)
                        ?: error("World not found: $worldUUID")

                    world.getBlockAt(int, int, int)
                }
            }
        )
    }

    protected fun location(
        name: String
    ): PersistentDataKey<ByteArray, Location> {
        return complex(
            name,
            {
                ByteBuffer.allocate(48).apply {
                    val worldUUID = it.world?.uid
                    putLong(worldUUID?.mostSignificantBits ?: 0L)
                    putLong(worldUUID?.leastSignificantBits ?: 0L)
                    putDouble(it.x)
                    putDouble(it.y)
                    putDouble(it.z)
                    putFloat(it.yaw)
                    putFloat(it.pitch)
                }.array()
            },
            {
                ByteBuffer.wrap(it).run {
                    val most = long
                    val least = long

                    val world = if (most == 0L && least == 0L) {
                        null
                    } else {
                        Bukkit.getWorld(UUID(most, least))
                    }

                    Location(
                        world,
                        double,
                        double,
                        double,
                        float,
                        float
                    )
                }
            }
        )
    }

    protected fun vector(
        name: String
    ): PersistentDataKey<ByteArray, Vector> {
        return complex(
            name,
            {
                ByteBuffer.allocate(24).apply {
                    putDouble(it.x)
                    putDouble(it.y)
                    putDouble(it.z)
                }.array()
            },
            {
                ByteBuffer.wrap(it).run {
                    Vector(double, double, double)
                }
            }
        )
    }

    protected fun itemStack(
        name: String
    ): PersistentDataKey<ByteArray, ItemStack> {
        return complex(
            name,
            { it.serializeAsBytes() },
            { ItemStack.deserializeBytes(it) }
        )
    }

    protected fun boolean(
        name: String
    ): PersistentDataKey<Byte, Boolean> {
        return complex(
            name,
            { if (it) 1.toByte() else 0.toByte() },
            { it != 0.toByte() }
        )
    }
}