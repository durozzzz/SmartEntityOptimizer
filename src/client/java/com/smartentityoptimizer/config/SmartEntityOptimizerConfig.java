package com.smartentityoptimizer.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.smartentityoptimizer.SmartEntityOptimizer;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class SmartEntityOptimizerConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("smartentityoptimizer.json");
	private static SmartEntityOptimizerConfig INSTANCE = defaults();

	public boolean enabled = true;
	public int targetFps = 60;
	public OptimizationStrength optimizationStrength = OptimizationStrength.MEDIUM;
	public double maxOptimizedDistance = 96.0D;
	public boolean ignorePlayers = true;
	public boolean ignoreHostileMobs = true;
	public boolean debugOverlay = false;

	private SmartEntityOptimizerConfig() {
	}

	public static SmartEntityOptimizerConfig get() {
		return INSTANCE;
	}

	public static void load() {
		if (!Files.exists(CONFIG_PATH)) {
			INSTANCE = defaults();
			save();
			return;
		}

		try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
			SmartEntityOptimizerConfig loaded = GSON.fromJson(reader, SmartEntityOptimizerConfig.class);
			INSTANCE = loaded == null ? defaults() : loaded.sanitized();
		} catch (IOException | RuntimeException exception) {
			SmartEntityOptimizer.LOGGER.warn("Failed to load SmartEntityOptimizer config, using defaults.", exception);
			INSTANCE = defaults();
		}

		save();
	}

	public static void save() {
		try {
			Files.createDirectories(CONFIG_PATH.getParent());
			try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
				GSON.toJson(INSTANCE.sanitized(), writer);
			}
		} catch (IOException exception) {
			SmartEntityOptimizer.LOGGER.warn("Failed to save SmartEntityOptimizer config.", exception);
		}
	}

	public SmartEntityOptimizerConfig copy() {
		SmartEntityOptimizerConfig copy = new SmartEntityOptimizerConfig();
		copy.enabled = enabled;
		copy.targetFps = targetFps;
		copy.optimizationStrength = optimizationStrength;
		copy.maxOptimizedDistance = maxOptimizedDistance;
		copy.ignorePlayers = ignorePlayers;
		copy.ignoreHostileMobs = ignoreHostileMobs;
		copy.debugOverlay = debugOverlay;
		return copy;
	}

	public void applyToLiveConfig() {
		INSTANCE.enabled = enabled;
		INSTANCE.targetFps = targetFps;
		INSTANCE.optimizationStrength = optimizationStrength;
		INSTANCE.maxOptimizedDistance = maxOptimizedDistance;
		INSTANCE.ignorePlayers = ignorePlayers;
		INSTANCE.ignoreHostileMobs = ignoreHostileMobs;
		INSTANCE.debugOverlay = debugOverlay;
		INSTANCE.sanitized();
	}

	private SmartEntityOptimizerConfig sanitized() {
		targetFps = clamp(targetFps, 20, 240);
		maxOptimizedDistance = Math.max(16.0D, Math.min(256.0D, maxOptimizedDistance));
		if (optimizationStrength == null) {
			optimizationStrength = OptimizationStrength.MEDIUM;
		}
		return this;
	}

	private static SmartEntityOptimizerConfig defaults() {
		return new SmartEntityOptimizerConfig();
	}

	private static int clamp(int value, int min, int max) {
		return Math.max(min, Math.min(max, value));
	}
}
