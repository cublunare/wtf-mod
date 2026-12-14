package ru.chtozdes.wtf;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.chtozdes.wtf.adv.Achievements;
import ru.chtozdes.wtf.command.WtfCommand;
import ru.chtozdes.wtf.config.WtfConfig;
import ru.chtozdes.wtf.core.Scheduler;
import ru.chtozdes.wtf.event.EventDirector;
import ru.chtozdes.wtf.event.Events;
import ru.chtozdes.wtf.event.ItemRenamer;
import ru.chtozdes.wtf.event.TempEntities;
import ru.chtozdes.wtf.item.ModItems;
import ru.chtozdes.wtf.secret.Secrets;

import java.io.IOException;
import java.nio.file.Path;

public class WtfMod implements ModInitializer {
	public static final String MOD_ID = "wtf";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final Scheduler SCHEDULER = new Scheduler(e -> LOGGER.error("Ошибка во временном эффекте", e));

	private static WtfConfig config = new WtfConfig();

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	public static WtfConfig config() {
		return config;
	}

	private static Path configFile() {
		return FabricLoader.getInstance().getConfigDir().resolve("wtf.json");
	}

	public static void reloadConfig() {
		try {
			config = WtfConfig.load(configFile());
			Events.fillDefaults(config);
			saveConfig();
		} catch (IOException e) {
			LOGGER.error("Не удалось прочитать настройки", e);
		}
	}

	public static void saveConfig() {
		try {
			config.save(configFile());
		} catch (IOException e) {
			LOGGER.error("Не удалось сохранить настройки", e);
		}
	}

	@Override
	public void onInitialize() {
		reloadConfig();
		ModItems.register();
		TempEntities.register();
		Secrets.register();
		Events.registerHooks();

		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> WtfCommand.register(dispatcher));
		ServerTickEvents.END_SERVER_TICK.register(this::tick);
		ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> TempEntities.onLoad(entity));
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			Achievements.grant(handler.player, "root");
			EventDirector.onJoin(handler.player);
		});
		// До сохранения мира: убрать временных мобов, шляпы и изменения размеров.
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> SCHEDULER.stopAll());
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			EventDirector.reset();
			Secrets.reset();
			TempEntities.reset();
		});
		LOGGER.info("Что здесь происходит?! Мод загружен.");
	}

	private void tick(MinecraftServer server) {
		SCHEDULER.tick();
		TempEntities.tick();
		EventDirector.tick(server);
		Secrets.tick(server);
		ItemRenamer.sweep(server);
	}
}
