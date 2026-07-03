package com.smartentityoptimizer;

import com.smartentityoptimizer.config.SmartEntityOptimizerConfig;
import com.smartentityoptimizer.hud.SmartEntityDebugOverlay;
import com.smartentityoptimizer.optimization.EntityOptimizationManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;

@Environment(EnvType.CLIENT)
public final class SmartEntityOptimizerClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		SmartEntityOptimizerConfig.load();
		EntityOptimizationManager.initialize();
		SmartEntityDebugOverlay.register();

		if (FabricLoader.getInstance().isModLoaded("entityculling")) {
			SmartEntityOptimizer.LOGGER.info("Entity Culling detected; EntityFrameBoost will leave occlusion decisions to Entity Culling.");
		}

		if (FabricLoader.getInstance().isModLoaded("iris")) {
			SmartEntityOptimizer.LOGGER.info("Iris detected; EntityFrameBoost shader-friendly entity simplifications are available.");
		}

		SmartEntityOptimizer.LOGGER.info("{} initialized with {} strength targeting {} FPS.",
				SmartEntityOptimizer.DISPLAY_NAME,
				SmartEntityOptimizerConfig.get().optimizationStrength,
				SmartEntityOptimizerConfig.get().targetFps);
	}
}
