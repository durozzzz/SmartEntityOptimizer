package com.smartentityoptimizer.mixin;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.smartentityoptimizer.optimization.EntityOptimizationManager;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Minecraft 26.2 passes an extracted camera state into the world renderer. */
@Mixin(LevelRenderer.class)
abstract class LevelRendererMixin {
	@Inject(method = "render", at = @At("HEAD"))
	private void smartentityoptimizer$beginWorldFrame(
			GraphicsResourceAllocator resourceAllocator,
			DeltaTracker deltaTracker,
			boolean renderBlockOutline,
			CameraRenderState cameraRenderState,
			Matrix4fc frustumMatrix,
			GpuBufferSlice fogBuffer,
			Vector4f fogColor,
			boolean drawSky,
			CallbackInfo callbackInfo
	) {
		EntityOptimizationManager.beginWorldFrame(
				Minecraft.getInstance().gameRenderer.mainCamera(),
				deltaTracker.getGameTimeDeltaPartialTick(false)
		);
	}
}
