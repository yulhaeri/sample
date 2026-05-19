package io.github.yulhaeri.sample.loader

import org.bukkit.Bukkit
import java.lang.reflect.InvocationTargetException

@Suppress("unused")
object LibraryLoader {
    private fun <T : Any> loadClass(
        className: String,
        type: Class<T>,
        vararg initArgs: Any?
    ): T {
        val parameterTypes = initArgs.map {
            it?.javaClass
                ?: throw IllegalArgumentException("Constructor arguments cannot contain null")
        }.toTypedArray()

        return try {
            val clazz = Class.forName(className, true, type.classLoader).asSubclass(type)
            val constructor = clazz.getConstructor(*parameterTypes)
            constructor.newInstance(*initArgs)
        } catch (e: ClassNotFoundException) {
            throw UnsupportedOperationException("${type.name} implementation not found: $className", e)
        } catch (e: NoSuchMethodException) {
            throw UnsupportedOperationException(
                "${type.name} constructor not found: (${parameterTypes.joinToString { it.simpleName }})",
                e
            )
        } catch (e: IllegalAccessException) {
            throw UnsupportedOperationException("${type.name} constructor is not visible", e)
        } catch (e: InstantiationException) {
            throw UnsupportedOperationException("${type.name} is abstract", e)
        } catch (e: InvocationTargetException) {
            throw UnsupportedOperationException(
                "${type.name} threw an exception while creating an instance",
                e.cause ?: e
            )
        }
    }

    fun <T : Any> loadImplement(type: Class<T>, vararg initArgs: Any?): T {
        val className = "${type.`package`.name}.internal.${type.simpleName}Impl"
        return loadClass(className, type, *initArgs)
    }

    fun <T : Any> loadNMS(type: Class<T>, vararg initArgs: Any?): T {
        val packageName = type.`package`.name
        val className = "NMS${type.simpleName}"

        val rootPackage = packageName.substringBeforeLast('.', "")
        val lastPackage = packageName.substringAfterLast('.')

        val candidates = sequenceOf(
            "$packageName.$libraryVersion.$className",
            "$rootPackage.$libraryVersion.$lastPackage.$className"
        ).distinct()

        for (candidate in candidates) {
            try {
                return loadClass(candidate, type, *initArgs)
            } catch (_: UnsupportedOperationException) {
            }
        }

        throw UnsupportedOperationException(
            "${type.name} does not support this version: $libraryVersion"
        )
    }

    private val minecraftVersion: String by lazy(LazyThreadSafetyMode.NONE) {
        Bukkit.getServer().minecraftVersion
    }

    private val libraryVersion: String by lazy(LazyThreadSafetyMode.NONE) {
        "v${minecraftVersion.replace('.', '_')}"
    }
}