package com.llamalad7.mixintests.gen

import org.objectweb.asm.Type

class InjectorBuilder {
    lateinit var target: Annotation
    private var static = false
    private var returnType = "void"
    lateinit var name: String
    private val arguments = mutableListOf<String>()
    var body: String = ""

    fun build() = """
$target
${if (static) "private static" else "private"} $returnType $name(
${arguments.joinToString(separator = ",\n").prependIndent(INDENT + INDENT)}
) {
${body.prependIndent(INDENT)}
}
""".trim()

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

    fun inject(
        method: String,
        at: Annotation
    ) {
        val type = Type.getMethodType(method.substring(method.indexOf('(')))
        target = Annotation(
            name = importInject,
            "method" to method,
            "at" to at
        )
        type.argumentTypes.forEachIndexed { index, type -> argument("arg$index", type.toSourceString()) }

        if (type.returnType.sort == Type.VOID) {
            argument("ci", importCallbackInfo)
        } else {
            argument("cir", "$importCallbackInfoReturnable<${type.returnType.toSourceString()}>")
        }
    }
}