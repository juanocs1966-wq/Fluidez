package dev.fluidez.mixin;

import dev.fluidez.culling.ParticleLimiter;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Todas las partículas del cliente pasan por ParticleEngine#add.
 * Las que sobran se descartan antes de crearse en la cola de render.
 */
@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
	@Inject(method = "add(Lnet/minecraft/client/particle/Particle;)V", at = @At("HEAD"), cancellable = true)
	private void fluidez$limitParticles(Particle particle, CallbackInfo ci) {
		if (ParticleLimiter.shouldDrop(particle)) {
			ci.cancel();
		}
	}
}
