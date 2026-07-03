package com.smartentityoptimizer.mixin;

import com.smartentityoptimizer.optimization.EntityOptimizationManager;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
	@Inject(method = "extractEntity", at = @At("HEAD"), cancellable = true)
	private <E extends Entity> void smartentityoptimizer$useCachedRenderState(E entity, float tickProgress, CallbackInfoReturnable<EntityRenderState> cir) {
		EntityRenderState cachedState = EntityOptimizationManager.getCachedStateIfSkipping(entity, tickProgress);
		if (cachedState != null) {
			cir.setReturnValue(cachedState);
		}
	}

	@Inject(method = "extractEntity", at = @At("RETURN"))
	private <E extends Entity> void smartentityoptimizer$cacheRenderState(E entity, float tickProgress, CallbackInfoReturnable<EntityRenderState> cir) {
		EntityOptimizationManager.cacheExtractedState(entity, cir.getReturnValue(), tickProgress);
	}
}
