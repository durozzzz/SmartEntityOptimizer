package com.smartentityoptimizer.mixin;

import com.smartentityoptimizer.optimization.EntityOptimizationManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
	@Inject(method = "finalizeRenderState", at = @At("HEAD"))
	private void smartentityoptimizer$prepareVisualPlan(Entity entity, EntityRenderState renderState, CallbackInfo ci) {
		EntityOptimizationManager.prepareExtractedState(entity, renderState);
	}

	@Inject(method = "extractShadow", at = @At("HEAD"), cancellable = true)
	private void smartentityoptimizer$skipLowPriorityShadowExtraction(EntityRenderState renderState, Minecraft minecraft, Level level, CallbackInfo ci) {
		if (EntityOptimizationManager.shouldSkipShadowExtraction(renderState)) {
			// Vanilla scans nearby blocks to construct every entity shadow. Skip the scan entirely for planned low-priority states.
			renderState.shadowRadius = 0.0F;
			renderState.shadowPieces.clear();
			ci.cancel();
		}
	}
}
