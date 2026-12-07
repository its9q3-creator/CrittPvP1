package com.fakefps.mixin;

import com.fakefps.ClickerMod;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "getTargetingMargin", at = @At("RETURN"), cancellable = true)
    private void clickl$expand(CallbackInfoReturnable<Float> cir) {
        if (ClickerMod.hitboxOn && ClickerMod.cfg != null && (Object) this instanceof PlayerEntity) {
            cir.setReturnValue(cir.getReturnValue() + ClickerMod.cfg.hitbox / 100.0f);
        }
    }
  }
