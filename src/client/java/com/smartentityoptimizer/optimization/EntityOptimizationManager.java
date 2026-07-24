package com.smartentityoptimizer.optimization;

import com.smartentityoptimizer.config.OptimizationStrength;
import com.smartentityoptimizer.config.SmartEntityOptimizerConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.WeakHashMap;

public final class EntityOptimizationManager {
	private static final Map<Entity, CachedRenderState> CACHED_STATES = new WeakHashMap<>();
	private static final Map<EntityRenderState, RenderPlan> STATE_PLANS = new IdentityHashMap<>();
	private static final int DENSITY_SCAN_INTERVAL = 10;

	private static Minecraft minecraft;
	private static long frameIndex;
	private static int currentFps;
	private static int nearbyEntityCount;
	private static int optimizedEntitiesThisFrame;
	private static int skippedAnimationUpdatesThisFrame;
	private static int simplifiedEntitiesThisFrame;
	private static int skippedLayerPassesThisFrame;
	private static int skippedShadowExtractionsThisFrame;
	private static int lastOptimizedEntities;
	private static int lastSkippedAnimationUpdates;
	private static int lastSimplifiedEntities;
	private static int lastSkippedLayerPasses;
	private static int lastSkippedShadowExtractions;
	private static OptimizationMode currentMode = OptimizationMode.OFF;
	private static boolean initialized;

	private EntityOptimizationManager() {
	}

	public static void initialize() {
		minecraft = Minecraft.getInstance();
		initialized = true;
	}

	public static void beginWorldFrame(Camera camera, float tickProgress) {
		if (!initialized) {
			initialize();
		}

		frameIndex++;
		lastOptimizedEntities = optimizedEntitiesThisFrame;
		lastSkippedAnimationUpdates = skippedAnimationUpdatesThisFrame;
		lastSimplifiedEntities = simplifiedEntitiesThisFrame;
		lastSkippedLayerPasses = skippedLayerPassesThisFrame;
		lastSkippedShadowExtractions = skippedShadowExtractionsThisFrame;
		optimizedEntitiesThisFrame = 0;
		skippedAnimationUpdatesThisFrame = 0;
		simplifiedEntitiesThisFrame = 0;
		skippedLayerPassesThisFrame = 0;
		skippedShadowExtractionsThisFrame = 0;

		currentFps = minecraft == null ? 0 : minecraft.getFps();

		if (!SmartEntityOptimizerConfig.get().enabled) {
			currentMode = OptimizationMode.OFF;
			return;
		}

		if (frameIndex % DENSITY_SCAN_INTERVAL == 0) {
			nearbyEntityCount = countNearbyEntities(camera, tickProgress);
		}

		currentMode = modeForLevel(effectiveStrengthLevel());
	}

	public static EntityRenderState getCachedStateIfSkipping(Entity entity, float tickProgress) {
		if (!canOptimize(entity)) {
			return null;
		}

		CachedRenderState cached = frameDecisionFor(entity, tickProgress);
		if (cached.interval <= 1) {
			return null;
		}

		optimizedEntitiesThisFrame++;

		if (cached.renderState == null || frameIndex - cached.lastUpdatedFrame >= cached.interval) {
			return null;
		}

		refreshLightweightPosition(entity, cached.renderState, tickProgress);
		applyVisualPlan(cached.renderState, cached.renderPlan);
		cached.lastUsedFrame = frameIndex;
		skippedAnimationUpdatesThisFrame++;
		return cached.renderState;
	}

	/**
	 * Runs before vanilla finalizes a newly extracted state. This lets the shadow mixin
	 * avoid the costly shadow-block scan instead of merely discarding its result later.
	 */
	public static void prepareExtractedState(Entity entity, EntityRenderState renderState) {
		if (entity == null || renderState == null || entity.isRemoved() || !canOptimize(entity)) {
			return;
		}

		CachedRenderState cached = CACHED_STATES.get(entity);
		if (cached == null || cached.decisionFrame != frameIndex || cached.interval <= 1) {
			return;
		}

		associateRenderPlan(renderState, cached.renderPlan);
	}

	public static boolean shouldSkipShadowExtraction(EntityRenderState renderState) {
		RenderPlan plan = STATE_PLANS.get(renderState);
		if (plan == null || !plan.stripShadows) {
			return false;
		}

		plan.lastUsedFrame = frameIndex;
		skippedShadowExtractionsThisFrame++;
		return true;
	}

	public static void cacheExtractedState(Entity entity, EntityRenderState renderState, float tickProgress) {
		if (entity == null || renderState == null || entity.isRemoved()) {
			return;
		}

		if (!canOptimize(entity)) {
			CACHED_STATES.remove(entity);
			STATE_PLANS.remove(renderState);
			return;
		}

		CachedRenderState cached = frameDecisionFor(entity, tickProgress);
		if (cached.interval <= 1) {
			CACHED_STATES.remove(entity);
			STATE_PLANS.remove(renderState);
			return;
		}

		applyVisualPlan(renderState, cached.renderPlan);
		cached.renderState = renderState;
		cached.lastUpdatedFrame = frameIndex;
		cached.lastUsedFrame = frameIndex;

		if (frameIndex % 240 == 0) {
			CACHED_STATES.entrySet().removeIf(entry -> entry.getKey().isRemoved() || frameIndex - entry.getValue().lastUsedFrame > 240);
			STATE_PLANS.entrySet().removeIf(entry -> frameIndex - entry.getValue().lastUsedFrame > 240);
		}
	}

	public static boolean shouldSkipLivingEntityLayers(EntityRenderState renderState) {
		RenderPlan plan = STATE_PLANS.get(renderState);
		if (plan == null || !plan.skipLivingLayers) {
			return false;
		}

		plan.lastUsedFrame = frameIndex;
		skippedLayerPassesThisFrame++;
		return true;
	}

	public static int currentFps() {
		return currentFps;
	}

	public static int optimizedEntitiesLastFrame() {
		return lastOptimizedEntities;
	}

	public static int skippedAnimationUpdatesLastFrame() {
		return lastSkippedAnimationUpdates;
	}

	public static int simplifiedEntitiesLastFrame() {
		return lastSimplifiedEntities;
	}

	public static int skippedLayerPassesLastFrame() {
		return lastSkippedLayerPasses;
	}

	public static int skippedShadowExtractionsLastFrame() {
		return lastSkippedShadowExtractions;
	}

	public static OptimizationMode currentMode() {
		return currentMode;
	}

	public static int nearbyEntityCount() {
		return nearbyEntityCount;
	}

	private static boolean canOptimize(Entity entity) {
		SmartEntityOptimizerConfig config = SmartEntityOptimizerConfig.get();
		if (!config.enabled || entity == null || entity.isRemoved() || !entity.isAlive()) {
			return false;
		}

		if (minecraft == null || minecraft.player == null || minecraft.level == null) {
			return false;
		}

		if (entity == minecraft.player || entity == minecraft.getCameraEntity()) {
			return false;
		}

		if (isCriticalEntity(entity, config)) {
			return false;
		}

		double maxDistanceSq = config.maxOptimizedDistance * config.maxOptimizedDistance;
		return entity.distanceToSqr(minecraft.getCameraEntity() == null ? minecraft.player : minecraft.getCameraEntity()) <= maxDistanceSq;
	}

	private static boolean isCriticalEntity(Entity entity, SmartEntityOptimizerConfig config) {
		if (config.ignorePlayers && entity instanceof Player) {
			return true;
		}

		if (config.ignoreHostileMobs && entity instanceof Enemy) {
			return true;
		}

		return entity instanceof Projectile
				|| entity instanceof PrimedTnt
				|| entity instanceof LightningBolt
				|| entity instanceof EndCrystal
				|| entity instanceof EnderDragon
				|| entity instanceof WitherBoss
				|| isCrosshairEntity(entity);
	}

	private static int calculateUpdateInterval(Entity entity, float tickProgress) {
		double score = scoreEntity(entity, tickProgress);
		int strengthLevel = effectiveStrengthLevel();

		if (score >= 78.0D) {
			return 1;
		}

		if (score >= 58.0D) {
			return switch (strengthLevel) {
				case 0 -> 2;
				case 1 -> 2;
				case 2 -> 3;
				default -> 4;
			};
		}

		if (score >= 36.0D) {
			return switch (strengthLevel) {
				case 0 -> 3;
				case 1 -> 4;
				case 2 -> 6;
				default -> 8;
			};
		}

		if (score >= 20.0D) {
			return switch (strengthLevel) {
				case 0 -> 4;
				case 1 -> 8;
				case 2 -> 12;
				default -> 16;
			};
		}

		return switch (strengthLevel) {
			case 0 -> 6;
			case 1 -> 10;
			case 2 -> 18;
			default -> 24;
		};
	}

	// Score only visual importance. The result never changes gameplay state; it only chooses how often to refresh render state.
	private static double scoreEntity(Entity entity, float tickProgress) {
		Entity cameraEntity = minecraft.getCameraEntity() == null ? minecraft.player : minecraft.getCameraEntity();
		double distanceSq = entity.distanceToSqr(cameraEntity);
		double distance = Math.sqrt(distanceSq);

		if (distance <= 6.0D) {
			return 100.0D;
		}

		double score = baseImportance(entity);

		if (distance <= 12.0D) {
			score += 35.0D;
		} else if (distance <= 24.0D) {
			score += 20.0D;
		} else if (distance <= 48.0D) {
			score += 5.0D;
		} else {
			score -= Math.min(30.0D, (distance - 48.0D) * 0.45D);
		}

		double facingDot = facingDot(cameraEntity, entity, tickProgress);
		if (facingDot > 0.985D && distance <= 64.0D) {
			return 100.0D;
		} else if (facingDot > 0.45D) {
			score += 14.0D;
		} else if (facingDot < -0.15D) {
			score -= 24.0D;
		}

		if (nearbyEntityCount > 220) {
			score -= 20.0D;
		} else if (nearbyEntityCount > 120) {
			score -= 12.0D;
		} else if (nearbyEntityCount > 70) {
			score -= 6.0D;
		}

		return Math.max(0.0D, Math.min(100.0D, score));
	}

	private static void applyVisualPlan(EntityRenderState renderState, RenderPlan plan) {
		if (plan == null) {
			return;
		}

		associateRenderPlan(renderState, plan);

		boolean simplified = false;
		if (plan.stripShadows) {
			renderState.shadowRadius = 0.0F;
			renderState.shadowPieces.clear();
			simplified = true;
		}

		if (plan.hideNameTags) {
			renderState.nameTag = null;
			renderState.scoreText = null;
			renderState.nameTagAttachment = null;
			simplified = true;
		}

		if (plan.suppressFireAnimation) {
			renderState.displayFireAnimation = false;
			simplified = true;
		}

		if (plan.skipLivingLayers) {
			simplified = true;
		}

		if (simplified) {
			simplifiedEntitiesThisFrame++;
		}
	}

	private static void associateRenderPlan(EntityRenderState renderState, RenderPlan plan) {
		if (plan == null) {
			return;
		}

		STATE_PLANS.put(renderState, plan);
		plan.lastUsedFrame = frameIndex;
	}

	private static CachedRenderState frameDecisionFor(Entity entity, float tickProgress) {
		CachedRenderState cached = CACHED_STATES.computeIfAbsent(entity, ignored -> new CachedRenderState());
		if (cached.decisionFrame != frameIndex) {
			cached.interval = calculateUpdateInterval(entity, tickProgress);
			cached.renderPlan = cached.interval <= 1 ? null : buildRenderPlan(entity, tickProgress, cached.interval);
			cached.decisionFrame = frameIndex;
		}
		return cached;
	}

	private static RenderPlan buildRenderPlan(Entity entity, float tickProgress, int interval) {
		SmartEntityOptimizerConfig config = SmartEntityOptimizerConfig.get();
		Entity cameraEntity = minecraft.getCameraEntity() == null ? minecraft.player : minecraft.getCameraEntity();
		double distance = Math.sqrt(entity.distanceToSqr(cameraEntity));
		boolean lowPriorityType = entity instanceof ItemEntity
				|| entity instanceof ArmorStand
				|| entity instanceof Animal
				|| entity instanceof AgeableMob
				|| !(entity instanceof LivingEntity);

		RenderPlan plan = new RenderPlan();
		plan.interval = interval;
		plan.stripShadows = config.reduceFarEntityShadows && interval >= 3 && distance >= 16.0D;
		plan.hideNameTags = config.hideDistantLowPriorityNameTags && !(entity instanceof Player) && lowPriorityType && interval >= 8 && distance >= 32.0D;
		plan.suppressFireAnimation = config.shaderFriendlyMode && lowPriorityType && interval >= 10 && distance >= 48.0D;
		plan.skipLivingLayers = config.shaderFriendlyMode
				&& config.simplifyDistantEntityLayers
				&& entity instanceof LivingEntity
				&& !(entity instanceof Player)
				&& !(entity instanceof Enemy)
				&& !(entity instanceof EnderDragon)
				&& !(entity instanceof WitherBoss)
				&& interval >= 6
				&& distance >= 32.0D
				&& facingDot(cameraEntity, entity, tickProgress) < 0.97D;
		return plan;
	}

	private static double baseImportance(Entity entity) {
		SmartEntityOptimizerConfig config = SmartEntityOptimizerConfig.get();

		if (entity instanceof Player) {
			return config.ignorePlayers ? 100.0D : 72.0D;
		}

		if (entity instanceof Enemy) {
			return config.ignoreHostileMobs ? 100.0D : 76.0D;
		}

		if (entity instanceof ArmorStand) {
			return 22.0D;
		}

		if (entity instanceof ItemEntity) {
			return 18.0D;
		}

		if (entity instanceof Animal || entity instanceof AgeableMob) {
			return 40.0D;
		}

		if (entity instanceof LivingEntity) {
			return 52.0D;
		}

		return 36.0D;
	}

	private static double facingDot(Entity cameraEntity, Entity entity, float tickProgress) {
		Vec3 eye = cameraEntity.getEyePosition(tickProgress);
		Vec3 toEntity = entity.getEyePosition(tickProgress).subtract(eye);
		double lengthSq = toEntity.lengthSqr();
		if (lengthSq < 1.0E-7D) {
			return 1.0D;
		}

		Vec3 view = cameraEntity.getViewVector(tickProgress).normalize();
		return view.dot(toEntity.normalize());
	}

	private static boolean isCrosshairEntity(Entity entity) {
		if (minecraft == null) {
			return false;
		}

		if (minecraft.crosshairPickEntity == entity) {
			return true;
		}

		HitResult hitResult = minecraft.hitResult;
		return hitResult instanceof EntityHitResult entityHitResult && entityHitResult.getEntity() == entity;
	}

	// Kept deliberately cheap so skipped frames still move entities to their current interpolated position.
	private static void refreshLightweightPosition(Entity entity, EntityRenderState renderState, float tickProgress) {
		renderState.x = entity.xOld + (entity.getX() - entity.xOld) * tickProgress;
		renderState.y = entity.yOld + (entity.getY() - entity.yOld) * tickProgress;
		renderState.z = entity.zOld + (entity.getZ() - entity.zOld) * tickProgress;

		Entity cameraEntity = minecraft.getCameraEntity() == null ? minecraft.player : minecraft.getCameraEntity();
		if (cameraEntity != null) {
			renderState.distanceToCameraSq = cameraEntity.distanceToSqr(renderState.x, renderState.y, renderState.z);
		}
	}

	private static int effectiveStrengthLevel() {
		OptimizationStrength configured = SmartEntityOptimizerConfig.get().optimizationStrength;
		int densityBoost = nearbyEntityCount > 70 ? 1 : 0;
		return Math.min(3, configured.level() + densityBoost);
	}

	private static OptimizationMode modeForLevel(int level) {
		return switch (level) {
			case 0 -> OptimizationMode.LOW;
			case 1 -> OptimizationMode.MEDIUM;
			case 2 -> OptimizationMode.HIGH;
			default -> OptimizationMode.TURBO;
		};
	}

	private static int countNearbyEntities(Camera camera, float tickProgress) {
		if (minecraft == null || minecraft.level == null || camera == null) {
			return 0;
		}

		Vec3 cameraPosition = camera.position();
		double maxDistance = Math.min(64.0D, SmartEntityOptimizerConfig.get().maxOptimizedDistance);
		double maxDistanceSq = maxDistance * maxDistance;
		int count = 0;

		for (Entity entity : minecraft.level.entitiesForRendering()) {
			if (entity != minecraft.player && entity.distanceToSqr(cameraPosition) <= maxDistanceSq) {
				count++;
			}
		}

		return count;
	}

	private static final class CachedRenderState {
		private EntityRenderState renderState;
		private RenderPlan renderPlan;
		private long decisionFrame = Long.MIN_VALUE;
		private int interval;
		private long lastUpdatedFrame;
		private long lastUsedFrame;
	}

	private static final class RenderPlan {
		private int interval;
		private boolean stripShadows;
		private boolean hideNameTags;
		private boolean suppressFireAnimation;
		private boolean skipLivingLayers;
		private long lastUsedFrame;
	}
}
