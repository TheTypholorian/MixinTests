package com.llamalad7.mixintests.gen

import org.objectweb.asm.Type

val allInjectors = listOf(
    InjectorType.WrapWithCondition,
    InjectorType.WrapMethod,
    InjectorType.WrapOperation,
    InjectorType.ModifyExpressionValue,
    InjectorType.ModifyReceiver,
    InjectorType.ModifyReturnValue,
    InjectorType.Inject,
    InjectorType.ModifyArg,
    InjectorType.ModifyArgs,
    InjectorType.ModifyConstant,
    InjectorType.ModifyVariable,
    InjectorType.Redirect
).associateBy { it.javaClass.simpleName }
val allInvokeInsnInjectors = allInjectors.values
    .filterIsInstance<InjectorType.TargetsInvokeInstruction>()
    .associateBy { it.javaClass.simpleName }

abstract class InjectorType {
    abstract val import: String

    abstract class TargetsInvokeInstruction : InjectorType() {
        abstract fun applySilent(builder: InjectorBuilder, method: String, at: Annotation)
    }

    object WrapWithCondition : TargetsInvokeInstruction() {
        override val import: String
            get() = importWrapWithCondition

        override fun applySilent(builder: InjectorBuilder, method: String, at: Annotation) {
            val type = at.getMethodType()
            builder.target = Annotation(
                name = import,
                "method" to method,
                "at" to at
            )
            builder.returnType = "boolean"
            type.argumentTypes.forEachIndexed { index, type -> builder.argument("arg$index", type.toSourceString()) }

            builder.body.add("return true;")
        }
    }

    object WrapMethod : InjectorType() {
        override val import: String
            get() = importWrapMethod

        fun applySilent(builder: InjectorBuilder, method: String) {
            val type = Type.getMethodType(method.substring(method.indexOf('(')))
            builder.target = Annotation(
                name = import,
                "method" to method
            )
            builder.returnType = type.returnType.toSourceString()
            type.argumentTypes.forEachIndexed { index, type -> builder.argument("arg$index", type.toSourceString()) }
            builder.argument("original", "$importOperation<${type.returnType.toSourceString()}>")
            builder.body.add("original.call(${type.argumentTypes.indices.joinToString(separator = ", ") { "arg$it" }});")
        }
    }

    object WrapOperation : TargetsInvokeInstruction() {
        override val import: String
            get() = importWrapOperation

        override fun applySilent(builder: InjectorBuilder, method: String, at: Annotation) {
            val type = at.getMethodType()
            builder.target = Annotation(
                name = import,
                "method" to method,
                "at" to at
            )
            builder.returnType = type.returnType.toSourceString()
            type.argumentTypes.forEachIndexed { index, type -> builder.argument("arg$index", type.toSourceString()) }
            builder.argument("original", "$importOperation<${type.returnType.toSourceString()}>")
            builder.body.add("original.call(${type.argumentTypes.indices.joinToString(separator = ", ") { "arg$it" }});")
        }
    }

    object ModifyExpressionValue : TargetsInvokeInstruction() {
        override val import: String
            get() = importModifyExpressionValue

        override fun applySilent(builder: InjectorBuilder, method: String, at: Annotation) {
            val type = at.getMethodType()
            builder.target = Annotation(
                name = import,
                "method" to method,
                "at" to at
            )
            builder.returnType = type.returnType.toSourceString()
            builder.argument("original", builder.returnType)
            builder.body.add("return original;")
        }
    }

    object ModifyReceiver : TargetsInvokeInstruction() {
        override val import: String
            get() = importModifyReceiver

        override fun applySilent(builder: InjectorBuilder, method: String, at: Annotation) {
            val type = at.getMethodType()
            val receiver = at.getReceiverType()
            builder.target = Annotation(
                name = import,
                "method" to method,
                "at" to at
            )
            builder.returnType = receiver.toSourceString()
            builder.argument("original", builder.returnType)
            type.argumentTypes.forEachIndexed { index, type -> builder.argument("arg$index", type.toSourceString()) }
            builder.body.add("return original;")
        }
    }

    object ModifyReturnValue : InjectorType() {
        override val import: String
            get() = importModifyReturnValue

        fun applySilent(builder: InjectorBuilder, method: String, at: Annotation) {
            val type = at.getMethodType()
            builder.target = Annotation(
                name = import,
                "method" to method,
                "at" to at
            )
            builder.returnType = type.returnType.toSourceString()
            builder.argument("original", builder.returnType)
            builder.body.add("return original;")
        }
    }

    object Inject : TargetsInvokeInstruction() {
        override val import: String
            get() = importInject

        override fun applySilent(builder: InjectorBuilder, method: String, at: Annotation) {
            val type = Type.getMethodType(method.substring(method.indexOf('(')))
            builder.target = Annotation(
                name = import,
                "method" to method,
                "at" to at
            )
            type.argumentTypes.forEachIndexed { index, type -> builder.argument("arg$index", type.toSourceString()) }

            if (type.returnType.sort == Type.VOID) {
                builder.argument("ci", importCallbackInfo)
            } else {
                builder.argument("cir", "$importCallbackInfoReturnable<${type.returnType.toSourceString()}>")
            }
        }
    }

    object ModifyArg : TargetsInvokeInstruction() {
        override val import: String
            get() = importModifyArg

        fun applySilent(builder: InjectorBuilder, method: String, at: Annotation, index: Int) {
            val type = at.getMethodType()
            builder.target = Annotation(
                name = import,
                "method" to method,
                "at" to at
            )
            builder.returnType = type.argumentTypes[index].toSourceString()
            builder.argument("arg", builder.returnType)
            builder.body.add("return arg;")
        }

        override fun applySilent(builder: InjectorBuilder, method: String, at: Annotation) {
            applySilent(builder, method, at, 0)
        }
    }

    object ModifyArgs : TargetsInvokeInstruction() {
        override val import: String
            get() = importModifyArgs

        override fun applySilent(builder: InjectorBuilder, method: String, at: Annotation) {
            builder.target = Annotation(
                name = import,
                "method" to method,
                "at" to at
            )
            builder.argument("args", importArgs)
        }
    }

    object ModifyConstant : InjectorType() {
        override val import: String
            get() = importModifyConstant

        fun applySilent(builder: InjectorBuilder, method: String, constant: Annotation, type: String) {
            builder.target = Annotation(
                name = import,
                "method" to method,
                "constant" to constant
            )
            builder.returnType = type
            builder.argument("value", type)
            builder.body.add("return value;")
        }
    }

    object ModifyVariable : InjectorType() {
        override val import: String
            get() = importModifyVariable

        fun applySilent(builder: InjectorBuilder, method: String, at: Annotation, type: String, ordinal: Int) {
            builder.target = Annotation(
                name = import,
                "method" to method,
                "at" to at,
                "ordinal" to ordinal
            )
            builder.returnType = type
            builder.argument("value", builder.returnType)
            builder.body.add("return value;")
        }
    }

    object Redirect : TargetsInvokeInstruction() {
        override val import: String
            get() = importRedirect

        override fun applySilent(builder: InjectorBuilder, method: String, at: Annotation) {
            val type = at.getMethodType()
            builder.target = Annotation(
                name = import,
                "method" to method,
                "at" to at
            )
            builder.returnType = type.returnType.toSourceString()
            type.argumentTypes.forEachIndexed { index, type -> builder.argument("arg$index", type.toSourceString()) }

            val methodName = (at.values["target"] as String).substringBefore('(').substringAfterLast(';')
            val args = type.argumentTypes.indices.joinToString(separator = ", ") { "arg$it" }

            if (builder.returnType == "void") {
                builder.body.add("$methodName($args);")
            } else {
                builder.body.add("return $methodName($args);")
            }
        }
    }
}