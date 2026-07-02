package com.smartentityoptimizer.optimization;

public enum OptimizationMode {
	OFF("Off"),
	LOW("Low"),
	MEDIUM("Medium"),
	HIGH("High"),
	EMERGENCY("Emergency");

	private final String displayName;

	OptimizationMode(String displayName) {
		this.displayName = displayName;
	}

	public String displayName() {
		return displayName;
	}
}
