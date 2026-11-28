import java.io.File
import kotlin.properties.ReadOnlyProperty

val codeFolder = File("src/test/java/com/llamalad7/mixintests/tests/mixins/mixinextras/jump")
val outputFolder = File("test-outputs/test/mixinextras/jump")

codeFolder.deleteRecursively()
outputFolder.deleteRecursively()

val indent = "    "

val imports = mutableSetOf<String>()

fun import(name: String): String {
    imports.add(name)
    return name.substringAfterLast('.')
}

fun byImport(name: String) = ReadOnlyProperty<Any?, String> { _, _ -> import(name) }

val importMixin by byImport("org.spongepowered.asm.mixin.Mixin")

// mixin tests
val importMixinTest by byImport("com.llamalad7.mixintests.ap.annotations.MixinTest")
val importTestOption by byImport("com.llamalad7.mixintests.ap.annotations.TestOption")

// injectors
val importAt by byImport("org.spongepowered.asm.mixin.injection.At")
val importWrapWithCondition by byImport("com.llamalad7.mixinextras.injector.v2.WrapWithCondition")
val importWrapMethod by byImport("com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod")
val importWrapOperation by byImport("com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation")
val importModifyExpressionValue by byImport("com.llamalad7.mixinextras.injector.ModifyExpressionValue")
val importModifyReceiver by byImport("com.llamalad7.mixinextras.injector.ModifyReceiver")
val importModifyReturnValue by byImport("com.llamalad7.mixinextras.injector.ModifyReturnValue")
val importInject by byImport("org.spongepowered.asm.mixin.injection.Inject")
val importModifyArg by byImport("org.spongepowered.asm.mixin.injection.ModifyArg")
val importModifyArgs by byImport("org.spongepowered.asm.mixin.injection.ModifyArgs")
val importModifyConstant by byImport("org.spongepowered.asm.mixin.injection.ModifyConstant")
val importModifyVariable by byImport("org.spongepowered.asm.mixin.injection.ModifyVariable")
val importRedirect by byImport("org.spongepowered.asm.mixin.injection.Redirect")

// sugars
val importBreakLoop by byImport("com.llamalad7.mixinextras.sugar.BreakLoop")
val importJump by byImport("com.llamalad7.mixinextras.sugar.Jump")
val importJumpStack by byImport("com.llamalad7.mixinextras.sugar.JumpStack")
val importLocal by byImport("com.llamalad7.mixinextras.sugar.Local")

// handles
val importCallbackInfo by byImport("org.spongepowered.asm.mixin.injection.callback.CallbackInfo")
val importCallbackInfoReturnable by byImport("org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable")
val importJumpInfo by byImport("com.llamalad7.mixinextras.sugar.jump.JumpInfo")

val jumpTargetName = "com.llamalad7.mixintests.tests.targets.JumpTarget"
val importJumpTarget by byImport(jumpTargetName)
val boxMethodName = "box()V"
val printMethodName = "L${jumpTargetName.replace('.', '/')};print(Ljava/lang/Object;)V"

data class Annotation(
    @JvmField
    val name: String,
    @JvmField
    val values: Map<String, Any>
) {
    constructor(name: String, vararg values: Pair<String, Any>) : this(name, mapOf(*values))

    override fun toString(): String {
        if (values.isEmpty()) {
            return "@$name"
        }

        return buildString {
            append("@$name(\n")

            values.map { (key, value) ->
                buildString {
                    append(key)
                    append(" = ")

                    when (value) {
                        is Number, is Annotation, is RawString -> append(value)
                        is String -> {
                            append('"')
                            append(value)
                            append('"')
                        }
                        else -> throw IllegalArgumentException("$key = ${value.javaClass.simpleName} $value")
                    }
                }
            }.joinTo(this, separator = ",\n") { it.prependIndent(indent + indent) }

            append("\n)")
        }
    }

    data class RawString(
        @JvmField
        val text: String
    ) {
        override fun toString() = text
    }
}

class InjectorBuilder {
    lateinit var target: Annotation
    private var static = false
    private var returnType = "void"
    lateinit var name: String
    private val arguments = mutableListOf<String>()
    lateinit var body: String

    fun static() {
        static = true
    }

    fun returnType(name: String) {
        returnType = name
    }

    fun argument(
        name: String,
        type: String,
        vararg annotations: Annotation
    ) {
        arguments.add(buildString {
            annotations.joinTo(this, separator = " ")

            if (annotations.isNotEmpty()) {
                append(' ')
            }

            append(type)
            append(' ')
            append(name)
        })
    }

    fun build() = """
$target
${if (static) "private static" else "private"} $returnType $name(
${arguments.joinToString(separator = ",\n").prependIndent(indent + indent)}
) {
${body.prependIndent(indent)}
}
""".trim()
}

fun createTest(
    name: String,
    targetClass: String,
    expectedOutput: String,
    vararg injectors: InjectorBuilder.() -> Unit
) {
    val mixinTest = importMixinTest
    val testOption = importTestOption
    val mixin = importMixin

    val pkg = "com.llamalad7.mixintests.tests.mixins.mixinextras.jump" + if (name.indexOf('.') == -1) "" else "." + name.substringBeforeLast('.')
    val testClassName = name.substringAfterLast('.')
    val injectorsString = injectors.joinToString(separator = "\n\n") {
        InjectorBuilder().apply(it).build()
    }
        .prependIndent(indent + indent)
    val importsString = imports.sorted().joinToString(separator = "\n") { "import $it;" }

    val code = """
package $pkg;

$importsString

@$mixinTest(box = $targetClass.class, minMixinExtras = "1.0.0", mixinExtras = $testOption.ON)
public class $testClassName {
    @$mixin($targetClass.class)
    static class TestMixin {
$injectorsString
    }
}
    """.trim()

    codeFolder.resolve(name.replace('.', '/') + ".java").also { it.parentFile.mkdirs() }.writeText(code)
    outputFolder.resolve(name.replace('.', '/') + "/output.txt").also { it.parentFile.mkdirs() }.writeText(expectedOutput)
    imports.clear()
}

fun inject(
    method: String,
    at: Annotation
) = Annotation(
    name = importInject,
    "method" to method,
    "at" to at
)

fun atInvoke(
    method: String,
    ordinal: Int? = null,
    shift: String? = null
) = Annotation(
    name = importAt,
    buildMap {
        put("value", "INVOKE")
        put("target", method)
        ordinal?.let { put("ordinal", it) }
        shift?.let { put("shift", Annotation.RawString("$importAt.Shift.${it}")) }
    }
)

fun jump(
    target: Annotation,
    shiftBeforeStack: Boolean? = null
) = Annotation(
    name = importJump,
    buildMap {
        put("target", target)
        shiftBeforeStack?.let { put("shiftBeforeStack", it) }
    }
)

createTest(
    name = "SimpleTest",
    targetClass = importJumpTarget,
    expectedOutput = "",
    {
        target = inject(boxMethodName, atInvoke(printMethodName))
        name = "cancel"
        argument("ci", importCallbackInfo)
        argument("jumpInfo", importJumpInfo, jump(atInvoke(printMethodName, shift = "AFTER")))
        body = "jumpInfo.jump();"
    }
)