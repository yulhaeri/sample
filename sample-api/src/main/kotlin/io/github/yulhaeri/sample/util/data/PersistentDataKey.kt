/*
 * Copyright (C) 2022 Monun
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package io.github.yulhaeri.sample.util.data

import org.bukkit.NamespacedKey
import org.bukkit.persistence.PersistentDataType

/**
 * [PersistentDataSupport] 에서 사용하는 키입니다.
 * [NamespacedKey] 와 [PersistentDataType] 를 결합한 클래스입니다
 *
 * @author Monun
 */
data class PersistentDataKey<T, Z>(
    val namespacedKey: NamespacedKey,
    val dataType: PersistentDataType<T, Z>
)