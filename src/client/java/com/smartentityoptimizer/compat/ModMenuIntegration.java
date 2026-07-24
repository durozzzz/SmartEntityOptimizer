package com.smartentityoptimizer.compat;

import com.smartentityoptimizer.SmartEntityOptimizer;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.Screen;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public final class ModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		if (!FabricLoader.getInstance().isModLoaded("cloth-config") || !hasClothConfigScreen()) {
			return parent -> parent;
		}

		return ModMenuIntegration::createClothConfigScreen;
	}

	private static boolean hasClothConfigScreen() {
		try {
			Class.forName("com.smartentityoptimizer.compat.ClothConfigScreenFactory", false, ModMenuIntegration.class.getClassLoader());
			return true;
		} catch (ClassNotFoundException exception) {
			return false;
		}
	}

	private static Screen createClothConfigScreen(Screen parent) {
		try {
			Class<?> factoryClass = Class.forName("com.smartentityoptimizer.compat.ClothConfigScreenFactory");
			Method createMethod = factoryClass.getMethod("create", Screen.class);
			Object screen = createMethod.invoke(null, parent);
			return screen instanceof Screen configScreen ? configScreen : parent;
		} catch (ClassNotFoundException | NoSuchMethodException | IllegalAccessException | InvocationTargetException exception) {
			SmartEntityOptimizer.LOGGER.warn("Unable to open SmartEntityOptimizer Cloth Config screen.", exception);
			return parent;
		}
	}
}
