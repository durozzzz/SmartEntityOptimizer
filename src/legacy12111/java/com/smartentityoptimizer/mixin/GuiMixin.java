package com.smartentityoptimizer.mixin;

import com.smartentityoptimizer.hud.SmartEntityDebugOverlay;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Uses Minecraft's native HUD render pass on 1.21.11 instead of Fabric API's newer HUD API. */
@Mixin(Gui.class)
abstract class GuiMixin {
	@Inject(method = "render", at = @At("TAIL"))
	private void smartentityoptimizer$renderDebugOverlay(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo callbackInfo) {
		SmartEntityDebugOverlay.render(graphics);
	}
}
