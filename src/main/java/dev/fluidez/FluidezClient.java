package dev.fluidez;

import com.mojang.brigadier.arguments.BoolArgumentType;
import dev.fluidez.config.FluidezConfig;
import dev.fluidez.culling.EntityCulling;
import dev.fluidez.culling.ParticleLimiter;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class FluidezClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		FluidezConfig.load();

		ClientTickEvents.END_CLIENT_TICK.register(client -> ParticleLimiter.onClientTick());

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
			ClientCommandManager.literal("fluidez")
				.executes(ctx -> status(ctx.getSource()))
				.then(ClientCommandManager.literal("reload").executes(ctx -> {
					FluidezConfig.load();
					ctx.getSource().sendFeedback(Component.literal("§a[Fluidez] Configuración recargada."));
					return 1;
				}))
				.then(ClientCommandManager.literal("enabled")
					.then(ClientCommandManager.argument("value", BoolArgumentType.bool()).executes(ctx -> {
						FluidezConfig.get().enabled = BoolArgumentType.getBool(ctx, "value");
						FluidezConfig.save();
						ctx.getSource().sendFeedback(Component.literal("§a[Fluidez] " + (FluidezConfig.get().enabled ? "Activado" : "Desactivado")));
						return 1;
					})))
		));

		FluidezConfig.LOGGER.info("Fluidez cargado");
	}

	private static int status(FabricClientCommandSource source) {
		FluidezConfig cfg = FluidezConfig.get();
		source.sendFeedback(Component.literal("§6[Fluidez] §f" + (cfg.enabled ? "§aactivo" : "§cdesactivado")
			+ " §7| FPS: §f" + Minecraft.getInstance().getFps()));
		source.sendFeedback(Component.literal("§7 Entidades recortadas desde la última consulta: §f" + EntityCulling.drainCulledCount()));
		source.sendFeedback(Component.literal("§7 Partículas descartadas (total): §f" + ParticleLimiter.droppedTotal()));
		source.sendFeedback(Component.literal("§7 Edita config/fluidez.json y usa §f/fluidez reload"));
		return 1;
	}
}
