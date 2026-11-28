package com.llamalad7.mixintests.gen

object JumpTests {
    fun generate() {
        val jumpTargetName = "com.llamalad7.mixintests.tests.targets.JumpTarget"
        val importJumpTarget by byImport(jumpTargetName)
        val boxMethodName = "box()V"
        val printMethodName = "L${jumpTargetName.replace('.', '/')};print(Ljava/lang/Object;)V"

        createTest(
            name = "SimpleTest",
            targetClass = importJumpTarget,
            expectedOutput = "",
            {
                inject(boxMethodName, atInvoke(printMethodName))
                name = "cancel"
                argument("jumpInfo", importJumpInfo, jump(atInvoke(printMethodName, shift = "AFTER")))
                body = "jumpInfo.jump();"
            }
        )
    }
}