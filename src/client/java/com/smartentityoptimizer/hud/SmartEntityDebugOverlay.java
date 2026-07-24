package com.smartentityoptimizer.hud;

import com.smartentityoptimizer.SmartEntityOptimizer;
import com.smartentityoptimizer.config.SmartEntityOptimizerConfig;
import com.smartentityoptimizer.optimization.EntityOptimizationManager;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class SmartEntityDebugOverlay {
	private static final Identifier OVERLAY_ID = Identifier.fromNamespaceAndPath(SmartEntityOptimizer.MOD_ID, "debug_overlay");
	private static final int BACKGROUND = 0x96000000;
	private static final int TEXT = 0xFFE8F5E9;
	private static final int ACCENT = 0xFF7EE787;

	private SmartEntityDebugOverlay() {
	}

	public static void register() {
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, OVERLAY_ID, SmartEntityDebugOverlay::extractRenderState);
	}

	private static void extractRenderState(GuiGraphicsExtractor graphics, net.minecraft.client.DeltaTracker deltaTracker) {
		if (!SmartEntityOptimizerConfig.get().debugOverlay) {
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft == null || minecraft.font == null) {
			return;
		}

		Font font = minecraft.font;
		String[] lines = {
				SmartEntityOptimizer.DISPLAY_NAME,
				"FPS: " + EntityOptimizationManager.currentFps(),
				"Optimized entities: " + EntityOptimizationManager.optimizedEntitiesLastFrame(),
				"Skipped animation updates: " + EntityOptimizationManager.skippedAnimationUpdatesLastFrame(),
				"Simplified entities: " + EntityOptimizationManager.simplifiedEntitiesLastFrame(),
				"Skipped layer passes: " + EntityOptimizationManager.skippedLayerPassesLastFrame(),
				"Skipped shadow scans: " + EntityOptimizationManager.skippedShadowExtractionsLastFrame(),
				"Mode: " + EntityOptimizationManager.currentMode().displayName(),
				"Nearby entities: " + EntityOptimizationManager.nearbyEntityCount()
		};

		int x = 6;
		int y = 6;
		int width = 0;
		for (String line : lines) {
			width = Math.max(width, font.width(line));
		}

		int height = lines.length * 10 + 6;
		graphics.fill(x - 3, y - 3, x + width + 5, y + height, BACKGROUND);
		for (int index = 0; index < lines.length; index++) {
			graphics.text(font, lines[index], x, y + index * 10, index == 0 ? ACCENT : TEXT, true);
		}
	}
}
