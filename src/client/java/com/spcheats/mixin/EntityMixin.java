package com.spcheats.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

import com.spcheats.Config;
import com.spcheats.SinglePlayer;
import com.spcheats.Targets;

/**
 * ESP Glow: makes targeted entities render with the vanilla glowing outline,
 * which is visible through walls. Only affects what the client draws.
 */
@Mixin(Entity.class)
public abstract class EntityMixin {
	@Inject(method = "isCurrentlyGlowing", at = @At("HEAD"), cancellable = true)
	private void spcheats$forceGlow(CallbackInfoReturnable<Boolean> cir) {
		if (!Config.espGlow) return;

		Entity self = (Entity) (Object) this;
		if (!self.level().isClientSide()) return; // never touch the server side

		Minecraft mc = Minecraft.getInstance();
		if (!SinglePlayer.active(mc)) return;

		if (Targets.color(mc, self) != 0) {
			cir.setReturnValue(true);
		}
	}
}
