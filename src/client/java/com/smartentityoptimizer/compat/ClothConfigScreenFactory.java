package com.smartentityoptimizer.compat;

import com.smartentityoptimizer.config.OptimizationStrength;
import com.smartentityoptimizer.config.SmartEntityOptimizerConfig;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ClothConfigScreenFactory {
	private ClothConfigScreenFactory() {
	}

	public static Screen create(Screen parent) {
		SmartEntityOptimizerConfig draft = SmartEntityOptimizerConfig.get().copy();
		ConfigBuilder builder = ConfigBuilder.create()
				.setParentScreen(parent)
				.setTitle(Component.literal("EntityFrameBoost"));

		builder.setSavingRunnable(() -> {
			draft.applyToLiveConfig();
			SmartEntityOptimizerConfig.save();
		});

		ConfigEntryBuilder entries = builder.entryBuilder();
		ConfigCategory general = builder.getOrCreateCategory(Component.literal("General"));

		general.addEntry(entries.startBooleanToggle(Component.literal("Enabled"), draft.enabled)
				.setDefaultValue(true)
				.setTooltip(Component.literal("Master switch. Disabling returns entity rendering to vanilla behavior."))
				.setSaveConsumer(value -> draft.enabled = value)
				.build());

		general.addEntry(entries.startIntSlider(Component.literal("Target FPS"), draft.targetFps, 20, 240)
				.setDefaultValue(75)
				.setTextGetter(value -> Component.literal(value + " FPS"))
				.setTooltip(Component.literal("Adaptive mode becomes more aggressive when FPS falls below this target."))
				.setSaveConsumer(value -> draft.targetFps = value)
				.build());

		general.addEntry(entries.startEnumSelector(Component.literal("Optimization Strength"), OptimizationStrength.class, draft.optimizationStrength)
				.setDefaultValue(OptimizationStrength.HIGH)
				.setEnumNameProvider(value -> Component.literal(((OptimizationStrength) value).displayName()))
				.setTooltip(Component.literal("Higher strengths update low-priority entity visuals less often."))
				.setSaveConsumer(value -> draft.optimizationStrength = value)
				.build());

		general.addEntry(entries.startDoubleField(Component.literal("Max Optimized Distance"), draft.maxOptimizedDistance)
				.setDefaultValue(128.0D)
				.setMin(16.0D)
				.setMax(256.0D)
				.setTooltip(Component.literal("Entities beyond this distance are left alone to avoid surprising distant visual jumps."))
				.setSaveConsumer(value -> draft.maxOptimizedDistance = value)
				.build());

		general.addEntry(entries.startBooleanToggle(Component.literal("Shader Friendly Mode"), draft.shaderFriendlyMode)
				.setDefaultValue(true)
				.setTooltip(Component.literal("Reduces extra render passes for low-priority far entities, especially useful with Iris shaders."))
				.setSaveConsumer(value -> draft.shaderFriendlyMode = value)
				.build());

		general.addEntry(entries.startBooleanToggle(Component.literal("Simplify Distant Entity Layers"), draft.simplifyDistantEntityLayers)
				.setDefaultValue(true)
				.setTooltip(Component.literal("Skips expensive layers on low-priority distant living entities. Players, hostiles, bosses, and crosshair targets stay intact."))
				.setSaveConsumer(value -> draft.simplifyDistantEntityLayers = value)
				.build());

		general.addEntry(entries.startBooleanToggle(Component.literal("Reduce Far Entity Shadows"), draft.reduceFarEntityShadows)
				.setDefaultValue(true)
				.setTooltip(Component.literal("Removes tiny far entity shadow draws for optimized entities. This is often helpful with shaders."))
				.setSaveConsumer(value -> draft.reduceFarEntityShadows = value)
				.build());

		general.addEntry(entries.startBooleanToggle(Component.literal("Hide Distant Low-Priority Name Tags"), draft.hideDistantLowPriorityNameTags)
				.setDefaultValue(true)
				.setTooltip(Component.literal("Hides far name text for optimized low-priority entities while keeping players protected by default."))
				.setSaveConsumer(value -> draft.hideDistantLowPriorityNameTags = value)
				.build());

		general.addEntry(entries.startBooleanToggle(Component.literal("Ignore Players"), draft.ignorePlayers)
				.setDefaultValue(true)
				.setTooltip(Component.literal("When enabled, players are never visually throttled."))
				.setSaveConsumer(value -> draft.ignorePlayers = value)
				.build());

		general.addEntry(entries.startBooleanToggle(Component.literal("Ignore Hostile Mobs"), draft.ignoreHostileMobs)
				.setDefaultValue(true)
				.setTooltip(Component.literal("When enabled, hostile mobs are never visually throttled."))
				.setSaveConsumer(value -> draft.ignoreHostileMobs = value)
				.build());

		general.addEntry(entries.startBooleanToggle(Component.literal("Debug Overlay"), draft.debugOverlay)
				.setDefaultValue(false)
				.setTooltip(Component.literal("Shows FPS, optimized entities, skipped animation updates, simplifications, and current mode."))
				.setSaveConsumer(value -> draft.debugOverlay = value)
				.build());

		return builder.build();
	}
}
