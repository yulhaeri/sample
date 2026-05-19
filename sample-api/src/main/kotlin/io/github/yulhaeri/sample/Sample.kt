package io.github.yulhaeri.sample

import io.github.yulhaeri.sample.loader.LibraryLoader

interface Sample {
    companion object: Sample by LibraryLoader.loadImplement(Sample::class.java)

    fun ping()
}