package com.smartentityoptimizer.mixin;

import com.smartentityoptimizer.optimization.EntityOptimizationManager;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
	@Inject(method = "extractLevel", at = @At("HEAD"))
	private void smartentityoptimizer$beginWorldFrame(DeltaTracker deltaTracker, Camera camera, float tickProgress, CallbackInfo ci) {
		EntityOptimizationManager.beginWorldFrame(camera, tickProgress);
	}
}
