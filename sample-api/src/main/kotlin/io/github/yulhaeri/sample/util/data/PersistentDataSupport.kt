@file:Suppress("unused")

package io.github.yulhaeri.sample.util.data

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.decodeFromByteArray
import kotlinx.serialization.encodeToByteArray
import kotlinx.serialization.protobuf.ProtoBuf
import org.bukkit.NamespacedKey
import org.bukkit.persistence.PersistentDataContainer
import org.bukkit.persistence.PersistentDataHolder
import org.bukkit.persistence.PersistentDataType
import org.bukkit.plugin.java.JavaPlugin
import kotlin.reflect.KProperty

@JvmInline
value class PersistentDataSupport(
    val container: PersistentDataContainer
) {
    companion object {
        @OptIn(ExperimentalSerializationApi::class)
        val protoBuf = ProtoBuf

        val plugin: JavaPlugin by lazy(LazyThreadSafetyMode.NONE) {
            JavaPlugin.getProvidingPlugin(PersistentDataSupport::class.java)
        }

        @Suppress("DEPRECATION")
        private val tagContainerArrayType = PersistentDataType.TAG_CONTAINER_ARRAY

        @Suppress("UNCHECKED_CAST")
        fun <T> primitiveTypeOf(
            type: Class<T>
        ): PersistentDataType<T, T>? {
            val pdt = when (type) {
                Byte::class.javaObjectType,
                Byte::class.javaPrimitiveType ->
                    PersistentDataType.BYTE

                Short::class.javaObjectType,
                Short::class.javaPrimitiveType ->
                    PersistentDataType.SHORT

                Int::class.javaObjectType,
                Int::class.javaPrimitiveType ->
                    PersistentDataType.INTEGER

                Long::class.javaObjectType,
                Long::class.javaPrimitiveType ->
                    PersistentDataType.LONG

                Float::class.javaObjectType,
                Float::class.javaPrimitiveType ->
                    PersistentDataType.FLOAT

                Double::class.javaObjectType,
                Double::class.javaPrimitiveType ->
                    PersistentDataType.DOUBLE

                String::class.java ->
                    PersistentDataType.STRING

                ByteArray::class.java ->
                    PersistentDataType.BYTE_ARRAY

                IntArray::class.java ->
                    PersistentDataType.INTEGER_ARRAY

                LongArray::class.java ->
                    PersistentDataType.LONG_ARRAY

                Array<PersistentDataContainer>::class.java ->
                    tagContainerArrayType

                PersistentDataContainer::class.java ->
                    PersistentDataType.TAG_CONTAINER

                else -> null
            }

            return pdt as PersistentDataType<T, T>?
        }

        private fun namespacedKey(
            name: String
        ): NamespacedKey {
            return NamespacedKey(plugin, name)
        }
    }

    inline val isEmpty: Boolean
        get() = container.isEmpty

    operator fun <T : Any, Z : Any> get(
        key: PersistentDataKey<T, Z>
    ): Z? {
        return container.get(key.namespacedKey, key.dataType)
    }

    operator fun <T : Any, Z : Any> set(
        key: PersistentDataKey<T, Z>,
        value: Z
    ) {
        container.set(key.namespacedKey, key.dataType, value)
    }

    operator fun contains(
        key: PersistentDataKey<*, *>
    ): Boolean {
        return container.has(key.namespacedKey)
    }

    fun remove(
        key: PersistentDataKey<*, *>
    ) {
        container.remove(key.namespacedKey)
    }

    operator fun <T : Any, Z : Any> get(
        name: String,
        type: PersistentDataType<T, Z>
    ): Z? {
        return container.get(namespacedKey(name), type)
    }

    @OptIn(ExperimentalSerializationApi::class)
    inline operator fun <reified Z : Any> get(
        name: String
    ): Z? {
        val dataType = primitiveTypeOf(Z::class.java)

        if (dataType != null) {
            return get(name, dataType)
        }

        val bytes = get(name, PersistentDataType.BYTE_ARRAY)
            ?: return null

        return protoBuf.decodeFromByteArray(bytes)
    }

    fun <T : Any, Z : Any> set(
        name: String,
        type: PersistentDataType<T, Z>,
        value: Z
    ) {
        container.set(namespacedKey(name), type, value)
    }

    @OptIn(ExperimentalSerializationApi::class)
    inline operator fun <reified Z : Any> set(
        name: String,
        value: Z
    ) {
        val dataType = primitiveTypeOf(Z::class.java)

        if (dataType != null) {
            set(name, dataType, value)
            return
        }

        val bytes = protoBuf.encodeToByteArray(value)
        set(name, PersistentDataType.BYTE_ARRAY, bytes)
    }

    fun <T : Any, Z : Any> contains(
        name: String,
        type: PersistentDataType<T, Z>
    ): Boolean {
        return container.has(namespacedKey(name), type)
    }

    inline operator fun <reified Z : Any> contains(
        name: String
    ): Boolean {
        val type = primitiveTypeOf(Z::class.java)
            ?: PersistentDataType.BYTE_ARRAY

        return contains(name, type)
    }

    fun remove(
        name: String
    ) {
        container.remove(namespacedKey(name))
    }
}

inline val PersistentDataHolder.persistentData: PersistentDataSupport
    get() = PersistentDataSupport(persistentDataContainer)

inline operator fun <reified T : Any> PersistentDataSupport.getValue(
    thisRef: Any?,
    property: KProperty<*>
): T? {
    return get(property.name)
}