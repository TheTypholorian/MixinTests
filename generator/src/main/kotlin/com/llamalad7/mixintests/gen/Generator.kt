package com.llamalad7.mixintests.gen

import java.io.File

const val INDENT = "    "

val rootDir = File(System.getProperty("mixintests.gen.output_dir") ?: throw IllegalStateException("Must launch test generator through the 'genTests' task"))
val codeFolder = rootDir.resolve("src/test/java/com/llamalad7/mixintests/tests/mixins")
val testOutputFolder = rootDir.resolve("test-outputs/test")

fun main() {
    JumpTests.generate()
}