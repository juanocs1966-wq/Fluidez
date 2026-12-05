package dev.fluidez.mixin;

import dev.fluidez.culling.EntityCulling;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Se ejecuta antes de que vanilla decida si dibuja una entidad. Si es una entidad
 * decorativa lejana, devolvemos false y el juego se ahorra extraer su estado de render,
 * su modelo y su sombra.
 */
@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
	@Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
	private <E extends Entity> void fluidez$cullDistantEntities(E entity, Frustum frustum, double camX, double camY, double camZ,
			CallbackInfoReturnable<Boolean> cir) {
		if (EntityCulling.shouldCull(entity, camX, camY, camZ)) {
			cir.setReturnValue(false);
		}
	}
}
