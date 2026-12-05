package dev.fluidez.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Configuración en config/fluidez.json.
 * Los valores por defecto están pensados para no notarse en partida normal.
 * Una distancia de 0 desactiva ese recorte concreto.
 */
public final class FluidezConfig {
	public static final Logger LOGGER = LoggerFactory.getLogger("Fluidez");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("fluidez.json");

	private static FluidezConfig instance = new FluidezConfig();

	// --- Interruptor general ---
	public boolean enabled = true;

	// --- Recorte de entidades por distancia (bloques). Se escala con "Distancia de entidades" de vanilla ---
	public boolean entityCulling = true;
	/** Objetos tirados en el suelo. */
	public int droppedItemDistance = 48;
	/** Orbes de experiencia. */
	public int xpOrbDistance = 40;
	/** Marcos (normales y luminosos) y cuadros. */
	public int decorationDistance = 56;
	/** Soportes para armaduras. */
	public int armorStandDistance = 56;
	/** Flechas clavadas o en vuelo. */
	public int arrowDistance = 48;
	/** Mobs normales (no jefes ni jugadores). 0 = usar el comportamiento vanilla. */
	public int mobDistance = 0;

	// --- Partículas ---
	public boolean particleLimiter = true;
	/** No se crean partículas más lejos que esto de la cámara. */
	public int particleDistance = 64;
	/** Máximo de partículas nuevas por tick (20 ticks/s). Evita tirones con TNT, fuegos artificiales, granjas... */
	public int maxNewParticlesPerTick = 1500;

	// --- FPS con la ventana en segundo plano ---
	public boolean limitFpsWhenUnfocused = true;
	public int unfocusedFps = 30;

	public static FluidezConfig get() {
		return instance;
	}

	public static void load() {
		if (Files.exists(FILE)) {
			try (Reader reader = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
				FluidezConfig loaded = GSON.fromJson(reader, FluidezConfig.class);
				if (loaded != null) {
					instance = loaded;
				}
			} catch (Exception e) {
				LOGGER.warn("No se pudo leer {}, se usan valores por defecto", FILE, e);
				instance = new FluidezConfig();
			}
		}
		instance.sanitize();
		save(); // escribe las claves nuevas si el archivo era de una versión anterior
	}

	public static void save() {
		try {
			Files.createDirectories(FILE.getParent());
			try (Writer writer = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8)) {
				GSON.toJson(instance, writer);
			}
		} catch (IOException e) {
			LOGGER.warn("No se pudo guardar {}", FILE, e);
		}
	}

	private void sanitize() {
		droppedItemDistance = Math.max(0, droppedItemDistance);
		xpOrbDistance = Math.max(0, xpOrbDistance);
		decorationDistance = Math.max(0, decorationDistance);
		armorStandDistance = Math.max(0, armorStandDistance);
		arrowDistance = Math.max(0, arrowDistance);
		mobDistance = Math.max(0, mobDistance);
		particleDistance = Math.max(0, particleDistance);
		maxNewParticlesPerTick = Math.max(0, maxNewParticlesPerTick);
		unfocusedFps = Math.clamp(unfocusedFps, 5, 260);
	}
}
