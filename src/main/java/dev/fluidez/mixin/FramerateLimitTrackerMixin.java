package dev.fluidez.mixin;

import dev.fluidez.config.FluidezConfig;
import net.minecraft.client.FramerateLimitTracker;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Vanilla ya baja a 10 FPS si la ventana está minimizada, pero si solo está detrás
 * de otra ventana (Discord, navegador...) sigue renderizando a tope. Aquí se limita
 * a unfocusedFps (30 por defecto) para liberar GPU/CPU y bajar temperatura.
 * El juego sigue funcionando y se oye igual; solo se dibuja menos.
 */
@Mixin(FramerateLimitTracker.class)
public abstract class FramerateLimitTrackerMixin {
	@Inject(method = "getFramerateLimit", at = @At("RETURN"), cancellable = true)
	private void fluidez$limitWhenUnfocused(CallbackInfoReturnable<Integer> cir) {
		FluidezConfig cfg = FluidezConfig.get();
		if (!cfg.enabled || !cfg.limitFpsWhenUnfocused) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		if (mc != null && !mc.isWindowActive()) {
			int current = cir.getReturnValueI();
			if (current > cfg.unfocusedFps) {
				cir.setReturnValue(cfg.unfocusedFps);
			}
		}
	}
}
