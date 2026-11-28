package com.llamalad7.mixintests.tests.mixins.mixinextras.jump;

import com.llamalad7.mixinextras.sugar.Jump;
import com.llamalad7.mixinextras.sugar.jump.JumpInfo;
import com.llamalad7.mixintests.ap.annotations.MixinTest;
import com.llamalad7.mixintests.ap.annotations.TestOption;
import com.llamalad7.mixintests.tests.targets.JumpTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@MixinTest(box = JumpTarget.class, minMixinExtras = "1.0.0", mixinExtras = TestOption.ON)
public class SimpleTest {
    @Mixin(JumpTarget.class)
    static class TestMixin {
        @Inject(
                method = "box()V",
                at = @At(
                        value = "INVOKE",
                        target = "Lcom/llamalad7/mixintests/tests/targets/JumpTarget;print(Ljava/lang/Object;)V"
                )
        )
        private void cancel(
                CallbackInfo ci,
                @Jump(
                        target = @At(
                                value = "INVOKE",
                                target = "Lcom/llamalad7/mixintests/tests/targets/JumpTarget;print(Ljava/lang/Object;)V",
                                shift = At.Shift.AFTER
                        )
                ) JumpInfo jumpInfo
        ) {
            jumpInfo.jump();
        }
    }
}