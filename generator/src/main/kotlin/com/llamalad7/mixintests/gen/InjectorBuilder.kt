package com.llamalad7.mixintests.gen

class InjectorBuilder {
    lateinit var target: Annotation
    var static = false
    var returnType = "void"
    lateinit var name: String
    private val arguments = mutableListOf<String>()
    val body = mutableListOf<String>()

    fun build() = """
$target
${if (static) "private static" else "private"} $returnType $name(
${arguments.joinToString(separator = ",\n").prependIndent(INDENT + INDENT)}
) {
${body.joinToString(separator = "\n").prependIndent(INDENT)}
}
""".trim()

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
}