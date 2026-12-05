package dev.fluidez.culling;

import dev.fluidez.config.FluidezConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Descarta partículas que nadie va a ver (muy lejos de la cámara) y pone un tope
 * de partículas nuevas por tick para que explosiones o granjas no congelen el juego.
 * En juego normal no se llega al tope, así que no cambia nada visible.
 */
public final class ParticleLimiter {
	private static int spawnedThisTick;
	private static long droppedTotal;

	private ParticleLimiter() {
	}

	public static void onClientTick() {
		spawnedThisTick = 0;
	}

	public static boolean shouldDrop(Particle particle) {
		FluidezConfig cfg = FluidezConfig.get();
		if (!cfg.enabled || !cfg.particleLimiter) {
			return false;
		}

		if (cfg.maxNewParticlesPerTick > 0 && spawnedThisTick >= cfg.maxNewParticlesPerTick) {
			droppedTotal++;
			return true;
		}

		if (cfg.particleDistance > 0) {
			Entity camera = Minecraft.getInstance().getCameraEntity();
			if (camera != null) {
				Vec3 pos = particle.getBoundingBox().getCenter();
				double max = cfg.particleDistance;
				if (camera.distanceToSqr(pos) > max * max) {
					droppedTotal++;
					return true;
				}
			}
		}

		spawnedThisTick++;
		return false;
	}

	public static long droppedTotal() {
		return droppedTotal;
	}
}
