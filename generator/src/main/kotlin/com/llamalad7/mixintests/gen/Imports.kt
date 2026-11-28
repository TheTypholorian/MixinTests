package com.llamalad7.mixintests.gen

import org.objectweb.asm.Type
import kotlin.properties.ReadOnlyProperty

val imports = mutableSetOf<String>()

fun import(name: String): String {
    imports.add(name)
    return name.substringAfterLast('.')
}

fun byImport(name: String) = ReadOnlyProperty<Any?, String> { _, _ -> import(name) }

fun Type.toSourceString() = when (sort) {
    Type.OBJECT -> import(className)
    Type.ARRAY -> import(elementType.className) + "[]".repeat(dimensions)
    else -> className
}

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
val importOperation by byImport("com.llamalad7.mixinextras.injector.wrapoperation.Operation")
val importArgs by byImport("org.spongepowered.asm.mixin.injection.invoke.arg.Args")
