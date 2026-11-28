package com.llamalad7.mixintests.gen

import org.objectweb.asm.Type
import kotlin.text.indexOf
import kotlin.text.substring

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
        put("value", target)
        shiftBeforeStack?.let { put("shiftBeforeStack", it) }
    }
)

data class Annotation(
    val name: String,
    val values: Map<String, Any>
) {
    constructor(name: String, vararg values: Pair<String, Any>) : this(name, mapOf(*values))

    fun getMethodType(): Type {
        if (values["value"] != "INVOKE") {
            throw UnsupportedOperationException("Get method type of @At ${values["value"]}")
        }

        val method = values["target"] as? String ?: throw AssertionError(values.toString())
        return Type.getMethodType(method.substring(method.indexOf('(')))
    }

    fun getReceiverType(): Type {
        if (values["value"] != "INVOKE") {
            throw UnsupportedOperationException("Get method type of @At ${values["value"]}")
        }

        val method = values["target"] as? String ?: throw AssertionError(values.toString())
        return Type.getType(method.substring(0, method.indexOf(';') + 1))
    }

    override fun toString(): String {
        fun Any.valueToString() = when (this) {
            is Number, is Boolean, is Annotation, is RawString -> toString()
            is String -> "\"$this\""
            else -> throw IllegalArgumentException("${javaClass.simpleName} $this")
        }

        if (values.isEmpty()) {
            return "@$name"
        }

        if (values.size == 1 && values.entries.first().key == "value") {
            return "@$name(${values.entries.first().value.valueToString()})"
        }

        return buildString {
            append("@$name(\n")

            values.map { (key, value) ->
                buildString {
                    append(key)
                    append(" = ")
                    append(value.valueToString())
                }
            }.joinTo(this, separator = ",\n") { it.prependIndent(INDENT + INDENT) }

            append("\n)")
        }
    }

    data class RawString(
        val text: String
    ) {
        override fun toString() = text
    }
}