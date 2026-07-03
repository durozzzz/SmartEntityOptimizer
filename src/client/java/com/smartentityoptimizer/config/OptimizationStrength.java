package com.smartentityoptimizer.config;

public enum OptimizationStrength {
	LOW("Low", 0),
	MEDIUM("Medium", 1),
	HIGH("High", 2),
	TURBO("Turbo", 3);

	private final String displayName;
	private final int level;

	OptimizationStrength(String displayName, int level) {
		this.displayName = displayName;
		this.level = level;
	}

	public String displayName() {
		return displayName;
	}

	public int level() {
		return level;
	}
}
