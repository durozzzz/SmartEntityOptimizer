package com.smartentityoptimizer.mixin;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.smartentityoptimizer.optimization.EntityOptimizationManager;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.LevelRenderer;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 1.21.11 begins world rendering from renderLevel rather than extractLevel. */
@Mixin(LevelRenderer.class)
abstract class LevelRendererMixin {
	@Inject(method = "renderLevel", at = @At("HEAD"))
	private void smartentityoptimizer$beginWorldFrame(
			GraphicsResourceAllocator resourceAllocator,
			DeltaTracker deltaTracker,
			boolean renderBlockOutline,
			Camera camera,
			Matrix4f modelViewMatrix,
			Matrix4f projectionMatrix,
			Matrix4f frustumMatrix,
			GpuBufferSlice fogBuffer,
			Vector4f fogColor,
			boolean drawSky,
			CallbackInfo callbackInfo
	) {
		EntityOptimizationManager.beginWorldFrame(camera, deltaTracker.getGameTimeDeltaPartialTick(false));
	}
}
