package com.llamalad7.mixintests.gen

import kotlin.collections.map

object JumpTests {
    fun createTestForAllInjectors(
        name: String,
        targetClass: String,
        targetMethod: String,
        targetInsn: Annotation,
        expectedOutput: String,
        config: InjectorBuilder.(name: String) -> Unit
    ) {
        createTests(
            name = name,
            targetClass = targetClass,
            *(allInvokeInsnInjectors.map<String, InjectorType.TargetsInvokeInstruction, Pair<String, TestBuilder.() -> Unit>> { (name, injector) ->
                name to {
                    this.expectedOutput = expectedOutput
                    injector {
                        injector.applySilent(this, targetMethod, targetInsn)
                        config(name)
                    }
                }
            }.toTypedArray())
        )
    }

    fun generate() {
        val jumpTarget = "com.llamalad7.mixintests.tests.targets.JumpTarget"
        val boxMethodName = "box()V"
        val printMethodName = "L${jumpTarget.replace('.', '/')};print(Ljava/lang/Object;)V"

        createTestForAllInjectors(
            name = "mixinextras.jump.skipOneInsn.SkipOneInsn",
            targetClass = jumpTarget,
            targetMethod = boxMethodName,
            targetInsn = atInvoke(printMethodName),
            expectedOutput = ""
        ) {
            name = "jumpOver$it"
            argument("jumpInfo", importJumpInfo, jump(atInvoke(printMethodName, shift = "AFTER")))
            body.addFirst("jumpInfo.jump();")
        }
    }
}