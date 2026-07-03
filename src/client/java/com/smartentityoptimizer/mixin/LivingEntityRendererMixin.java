package com.smartentityoptimizer.mixin;

import com.smartentityoptimizer.optimization.EntityOptimizationManager;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
	@Inject(method = "shouldRenderLayers", at = @At("HEAD"), cancellable = true)
	private void smartentityoptimizer$skipLowPriorityLayers(LivingEntityRenderState renderState, CallbackInfoReturnable<Boolean> cir) {
		if (EntityOptimizationManager.shouldSkipLivingEntityLayers(renderState)) {
			cir.setReturnValue(false);
		}
	}
}
