package ru.chtozdes.wtf.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/** Настройки мода. Хранятся в config/wtf.json. Класс не зависит от Minecraft. */
public class WtfConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
	/** Множители интервала для уровней 1..4. */
	private static final double[] LEVEL_MULTIPLIER = {0.0, 2.0, 1.0, 0.55, 0.3};
	public static final String[] LEVEL_NAMES = {"выключено", "лёгкая странность", "нормальное безумие", "что здесь происходит", "ПОЛНЫЙ АБСУРД"};

	/** 0 — случайные события выключены, 4 — максимум. */
	public int insanityLevel = 2;
	/** Интервал между бросками кубика для каждого игрока (на уровне 2). */
	public int minIntervalSeconds = 90;
	public int maxIntervalSeconds = 240;
	/** Вероятность, что при броске что-то произойдёт. */
	public double eventChance = 0.8;
	/** Минимальная пауза между событиями на всём сервере. */
	public int globalCooldownSeconds = 20;
	/** Сколько последних событий игрока не повторяются. */
	public int historySize = 6;
	/** Одно и то же событие не повторяется у игрока раньше этого времени. */
	public int sameEventCooldownSeconds = 600;
	public boolean allowPranks = true;
	public boolean allowBoss = true;
	public boolean allowItemRename = true;
	public boolean allowTeleportSwap = true;
	public Map<String, EventSettings> events = new LinkedHashMap<>();
	/** UUID игроков, отказавшихся от событий и розыгрышей (/wtf optout). */
	public Set<String> optedOut = new LinkedHashSet<>();

	public static class EventSettings {
		public boolean enabled = true;
		public double weight;

		public EventSettings(double weight) {
			this.weight = weight;
		}
	}

	public double intervalMultiplier() {
		return LEVEL_MULTIPLIER[insanityLevel];
	}

	public void sanitize() {
		insanityLevel = Math.max(0, Math.min(4, insanityLevel));
		minIntervalSeconds = Math.max(5, Math.min(86_400, minIntervalSeconds));
		maxIntervalSeconds = Math.max(minIntervalSeconds, Math.min(86_400, maxIntervalSeconds));
		eventChance = Double.isFinite(eventChance) ? Math.max(0, Math.min(1, eventChance)) : 0.8;
		globalCooldownSeconds = Math.max(0, globalCooldownSeconds);
		historySize = Math.max(0, Math.min(50, historySize));
		sameEventCooldownSeconds = Math.max(0, sameEventCooldownSeconds);
		if (events == null) events = new LinkedHashMap<>();
		if (optedOut == null) optedOut = new LinkedHashSet<>();
		events.values().removeIf(s -> s == null);
		for (EventSettings s : events.values()) {
			if (!Double.isFinite(s.weight) || s.weight < 0) s.weight = 0;
		}
	}

	/** Читает файл. Повреждённый файл сохраняется как .broken, а игра получает настройки по умолчанию. */
	public static WtfConfig load(Path file) throws IOException {
		WtfConfig config = null;
		if (Files.exists(file)) {
			try {
				config = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), WtfConfig.class);
			} catch (RuntimeException e) {
				Files.move(file, file.resolveSibling(file.getFileName() + ".broken"), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
			}
		}
		if (config == null) config = new WtfConfig();
		config.sanitize();
		return config;
	}

	public void save(Path file) throws IOException {
		Files.createDirectories(file.toAbsolutePath().getParent());
		Files.writeString(file, GSON.toJson(this), StandardCharsets.UTF_8);
	}
}
