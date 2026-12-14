package ru.chtozdes.wtf.event;

import ru.chtozdes.wtf.WtfMod;
import ru.chtozdes.wtf.config.WtfConfig;

import java.util.ArrayList;
import java.util.List;

/** Реестр всех случайных событий. */
public final class Events {
	private static final List<WtfEvent> ALL = new ArrayList<>();

	static {
		add("sheep_stare", 10, WtfEvent.Kind.NORMAL, MobEvents::sheepStare);
		add("cow_stalker", 10, WtfEvent.Kind.NORMAL, MobEvents::cowStalker);
		add("coward_creeper", 8, WtfEvent.Kind.NORMAL, MobEvents::cowardCreeper);
		add("trader_zombie", 8, WtfEvent.Kind.NORMAL, TraderZombie::start);
		add("chicken_boss", 2, WtfEvent.Kind.BOSS, ChickenBoss::start);
		add("animal_disco", 9, WtfEvent.Kind.NORMAL, MobEvents::animalDisco);
		add("hat_fashion", 8, WtfEvent.Kind.NORMAL, MobEvents::hatFashion);
		add("villager_gossip", 8, WtfEvent.Kind.NORMAL, MobEvents::villagerGossip);
		add("item_rename", 7, WtfEvent.Kind.RENAME, WorldEvents::itemRename);
		add("tree_sounds", 10, WtfEvent.Kind.NORMAL, WorldEvents::treeSounds);
		add("chicken_rain", 4, WtfEvent.Kind.NORMAL, WorldEvents::chickenRain);
		add("parcel", 7, WtfEvent.Kind.NORMAL, WorldEvents::parcel);
		add("fake_achievement", 6, WtfEvent.Kind.NORMAL, PlayerEvents::fakeAchievement);
		add("narrator", 6, WtfEvent.Kind.NORMAL, PlayerEvents::narrator);
		add("low_gravity", 6, WtfEvent.Kind.NORMAL, PlayerEvents::lowGravity);
		add("size_change", 6, WtfEvent.Kind.PRANK, PlayerEvents::sizeChange);
		add("fake_creeper", 6, WtfEvent.Kind.PRANK, PlayerEvents::fakeCreeper);
		add("swap_places", 3, WtfEvent.Kind.SWAP, PlayerEvents::swapPlaces);
	}

	private Events() {
	}

	private static void add(String id, double weight, WtfEvent.Kind kind, java.util.function.Predicate<net.minecraft.server.level.ServerPlayer> start) {
		ALL.add(new WtfEvent(id, weight, kind, start));
	}

	public static List<WtfEvent> all() {
		return ALL;
	}

	public static WtfEvent byId(String id) {
		for (WtfEvent event : ALL) {
			if (event.id().equals(id)) return event;
		}
		return null;
	}

	/** Чтобы все события были видны и настраиваемы в config/wtf.json. */
	public static void fillDefaults(WtfConfig config) {
		for (WtfEvent event : ALL) {
			config.events.putIfAbsent(event.id(), new WtfConfig.EventSettings(event.defaultWeight()));
		}
	}

	public static void registerHooks() {
		TraderZombie.register();
		ChickenBoss.register();
		WtfMod.LOGGER.debug("Событий зарегистрировано: {}", ALL.size());
	}
}
