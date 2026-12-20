package com.kartik.frames.mixin;

import com.kartik.frames.SkinSpoof;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {
    @Inject(method = "getSkin", at = @At("HEAD"), cancellable = true)
    private void kartikframes$skin(CallbackInfoReturnable<PlayerSkin> cir) {
        PlayerSkin s = SkinSpoof.get(((AbstractClientPlayer) (Object) this).getUUID());
        if (s != null) cir.setReturnValue(s);
    }
}
