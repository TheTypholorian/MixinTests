package com.llamalad7.mixintests.gen

import java.io.File

const val INDENT = "    "

val rootDir = File(System.getProperty("mixintests.gen.output_dir") ?: throw IllegalStateException("Must launch test generator through the 'genTests' task"))
val codeFolder = rootDir.resolve("src/test/java/com/llamalad7/mixintests/tests/mixins/mixinextras/jump")
val testOutputFolder = rootDir.resolve("test-outputs/test/mixinextras/jump")

fun createTest(
    name: String,
    targetClass: String,
    expectedOutput: String,
    vararg injectors: InjectorBuilder.() -> Unit
) {
    val pkg = "com.llamalad7.mixintests.tests.mixins.mixinextras.jump" + if (name.indexOf('.') == -1) "" else "." + name.substringBeforeLast('.')
    val injectorsString = injectors.joinToString(separator = "\n\n") {
        InjectorBuilder().apply(it).build()
    }.prependIndent(INDENT + INDENT)
    val mixinTest = Annotation(
        name = importMixinTest,
        "box" to Annotation.RawString("$targetClass.class"),
        "minMixinExtras" to "1.0.0",
        "mixinExtras" to Annotation.RawString("$importTestOption.ON")
    )
    val mixin = Annotation(
        name = importMixin,
        "value" to Annotation.RawString("$targetClass.class")
    )

    val code = """
package $pkg;

${imports.sorted().joinToString(separator = "\n") { "import $it;" }}

$mixinTest
public class ${name.substringAfterLast('.')} {
${mixin.toString().prependIndent(INDENT)}
    static class TestMixin {
$injectorsString
    }
}
    """.trim()

    codeFolder.resolve(name.replace('.', '/') + ".java").also { it.parentFile.mkdirs() }.writeText(code)
    testOutputFolder.resolve(name.replace('.', '/') + "/output.txt").also { it.parentFile.mkdirs() }.writeText(expectedOutput)
    imports.clear()
}

fun main() {
    codeFolder.deleteRecursively()
    testOutputFolder.deleteRecursively()

    JumpTests.generate()
}