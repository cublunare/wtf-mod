package ru.chtozdes.wtf.event;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import ru.chtozdes.wtf.WtfMod;
import ru.chtozdes.wtf.adv.Achievements;
import ru.chtozdes.wtf.config.WtfConfig;
import ru.chtozdes.wtf.core.EventPicker;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

/** Решает, когда и с кем случается безумие. */
public final class EventDirector {
	private static final Random RANDOM = new Random();
	private static final EventPicker PICKER = new EventPicker();
	private static final Map<UUID, Long> NEXT_ROLL = new HashMap<>();
	private static final Map<UUID, Integer> EXPERIENCED = new HashMap<>();
	private static long quietUntil;

	private EventDirector() {
	}

	public static boolean isOptedOut(ServerPlayer player) {
		return WtfMod.config().optedOut.contains(player.getUUID().toString());
	}

	/** Можно ли вообще втягивать этого игрока в происходящее. */
	public static boolean isFairGame(ServerPlayer player) {
		return player.isAlive() && !player.isSpectator() && !isOptedOut(player);
	}

	public static void onJoin(ServerPlayer player) {
		NEXT_ROLL.remove(player.getUUID());
	}

	/** Сбросить расписание (после смены настроек). */
	public static void reschedule() {
		NEXT_ROLL.clear();
	}

	public static void reset() {
		NEXT_ROLL.clear();
		EXPERIENCED.clear();
		PICKER.clear();
		quietUntil = 0;
	}

	public static void tick(MinecraftServer server) {
		WtfConfig config = WtfMod.config();
		if (config.insanityLevel == 0 || server.getTickCount() % 20 != 0) return;
		long now = server.getTickCount();
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			UUID id = player.getUUID();
			Long next = NEXT_ROLL.get(id);
			if (next == null) {
				NEXT_ROLL.put(id, now + interval(config));
				continue;
			}
			if (now < next || now < quietUntil || !isFairGame(player)) continue;
			NEXT_ROLL.put(id, now + interval(config));
			if (RANDOM.nextDouble() < config.eventChance) {
				runRandom(player);
			}
		}
	}

	private static long interval(WtfConfig config) {
		int seconds = config.minIntervalSeconds + RANDOM.nextInt(config.maxIntervalSeconds - config.minIntervalSeconds + 1);
		return Math.max(100, Math.round(seconds * 20 * config.intervalMultiplier()));
	}

	public static boolean isAllowed(WtfEvent event) {
		WtfConfig config = WtfMod.config();
		WtfConfig.EventSettings settings = config.events.get(event.id());
		if (settings != null && !settings.enabled) return false;
		return switch (event.kind()) {
			case NORMAL -> true;
			case PRANK -> config.allowPranks;
			case BOSS -> config.allowBoss;
			case RENAME -> config.allowItemRename;
			case SWAP -> config.allowPranks && config.allowTeleportSwap;
		};
	}

	private static void runRandom(ServerPlayer player) {
		WtfConfig config = WtfMod.config();
		List<EventPicker.Candidate> candidates = new ArrayList<>();
		for (WtfEvent event : Events.all()) {
			if (!isAllowed(event)) continue;
			WtfConfig.EventSettings settings = config.events.get(event.id());
			candidates.add(new EventPicker.Candidate(event.id(), settings == null ? event.defaultWeight() : settings.weight));
		}
		Set<String> failed = new HashSet<>();
		long now = player.level().getServer().getTickCount();
		while (true) {
			String id = PICKER.pick(player.getUUID(), candidates, failed, now,
					config.sameEventCooldownSeconds * 20L, config.historySize, RANDOM);
			if (id == null) return;
			if (run(Events.byId(id), player)) return;
			failed.add(id);
		}
	}

	/** Запускает событие (случайное или по команде) и запоминает его. */
	public static boolean run(WtfEvent event, ServerPlayer player) {
		boolean started;
		try {
			started = event.start().test(player);
		} catch (RuntimeException e) {
			WtfMod.LOGGER.error("Событие {} сломалось", event.id(), e);
			return false;
		}
		if (!started) return false;
		long now = player.level().getServer().getTickCount();
		PICKER.remember(player.getUUID(), event.id(), now);
		quietUntil = now + WtfMod.config().globalCooldownSeconds * 20L;
		if (EXPERIENCED.merge(player.getUUID(), 1, Integer::sum) >= 10) {
			Achievements.grant(player, "feature");
		}
		return true;
	}
}
