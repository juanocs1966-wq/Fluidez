package dev.fluidez.culling;

import dev.fluidez.config.FluidezConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Decide si una entidad "decorativa" está demasiado lejos para que merezca la pena dibujarla.
 * Solo se recortan cosas que a esa distancia ocupan unos pocos píxeles; jugadores, jefes,
 * entidades brillantes, montadas o con nombre visible nunca se tocan (o reciben más margen).
 */
public final class EntityCulling {
	private static long culledThisFrame;

	private EntityCulling() {
	}

	public static boolean shouldCull(Entity entity, double camX, double camY, double camZ) {
		FluidezConfig cfg = FluidezConfig.get();
		if (!cfg.enabled || !cfg.entityCulling) {
			return false;
		}

		Minecraft mc = Minecraft.getInstance();
		if (entity == mc.getCameraEntity() || entity instanceof Player) {
			return false;
		}
		// Nunca ocultar cosas que el jugador debe ver: brillo (flechas espectrales, Glowing), vehículos ocupados.
		if (entity.isCurrentlyGlowing() || entity.isVehicle() || entity.isPassenger()) {
			return false;
		}

		int distance = distanceFor(entity, cfg);
		if (distance <= 0) {
			return false; // vanilla decide
		}

		// Los hologramas de servidores (soportes con nombre visible) reciben margen extra.
		if (entity.isCustomNameVisible()) {
			distance += 16;
		}

		double scale = mc.options.entityDistanceScaling().get();
		double max = distance * scale;

		double dx = entity.getX() - camX;
		double dy = entity.getY() - camY;
		double dz = entity.getZ() - camZ;
		boolean cull = dx * dx + dy * dy + dz * dz > max * max;
		if (cull) {
			culledThisFrame++;
		}
		return cull;
	}

	private static int distanceFor(Entity entity, FluidezConfig cfg) {
		EntityType<?> type = entity.getType();
		if (type == EntityType.ITEM) {
			return cfg.droppedItemDistance;
		}
		if (type == EntityType.EXPERIENCE_ORB) {
			return cfg.xpOrbDistance;
		}
		if (type == EntityType.ITEM_FRAME || type == EntityType.GLOW_ITEM_FRAME || type == EntityType.PAINTING) {
			return cfg.decorationDistance;
		}
		if (type == EntityType.ARMOR_STAND) {
			return cfg.armorStandDistance;
		}
		if (type == EntityType.ARROW || type == EntityType.SPECTRAL_ARROW) {
			return cfg.arrowDistance;
		}
		if (cfg.mobDistance > 0 && entity instanceof LivingEntity living && !isBoss(type) && living.getMaxHealth() < 100f) {
			return cfg.mobDistance;
		}
		return 0;
	}

	private static boolean isBoss(EntityType<?> type) {
		return type == EntityType.ENDER_DRAGON || type == EntityType.WITHER
			|| type == EntityType.WARDEN || type == EntityType.ELDER_GUARDIAN;
	}

	/** Devuelve cuántas entidades se han recortado desde la última llamada (para /fluidez). */
	public static long drainCulledCount() {
		long v = culledThisFrame;
		culledThisFrame = 0;
		return v;
	}
}
