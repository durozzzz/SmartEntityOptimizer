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
				.setTitle(Component.literal("SmartEntityOptimizer"));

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
				.setDefaultValue(60)
				.setTextGetter(value -> Component.literal(value + " FPS"))
				.setTooltip(Component.literal("Adaptive mode becomes more aggressive when FPS falls below this target."))
				.setSaveConsumer(value -> draft.targetFps = value)
				.build());

		general.addEntry(entries.startEnumSelector(Component.literal("Optimization Strength"), OptimizationStrength.class, draft.optimizationStrength)
				.setDefaultValue(OptimizationStrength.MEDIUM)
				.setEnumNameProvider(value -> Component.literal(((OptimizationStrength) value).displayName()))
				.setTooltip(Component.literal("Higher strengths update low-priority entity visuals less often."))
				.setSaveConsumer(value -> draft.optimizationStrength = value)
				.build());

		general.addEntry(entries.startDoubleField(Component.literal("Max Optimized Distance"), draft.maxOptimizedDistance)
				.setDefaultValue(96.0D)
				.setMin(16.0D)
				.setMax(256.0D)
				.setTooltip(Component.literal("Entities beyond this distance are left alone to avoid surprising distant visual jumps."))
				.setSaveConsumer(value -> draft.maxOptimizedDistance = value)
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
				.setTooltip(Component.literal("Shows FPS, optimized entities, skipped animation updates, and current mode."))
				.setSaveConsumer(value -> draft.debugOverlay = value)
				.build());

		return builder.build();
	}
}
