package ru.chtozdes.wtf.core;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

/**
 * Взвешенный выбор события без повторов: исключает последние N событий игрока,
 * последнее событие на сервере и события на персональной перезарядке.
 */
public class EventPicker {
	public record Candidate(String id, double weight) {
	}

	private final Map<UUID, Deque<String>> history = new HashMap<>();
	private final Map<UUID, Map<String, Long>> lastSeen = new HashMap<>();
	private String lastGlobal;

	/** @return id события или null, если подходящих нет (лучше тишина, чем повтор). */
	public String pick(UUID player, List<Candidate> candidates, Set<String> excluded, long now,
			long sameEventCooldown, int historySize, Random random) {
		Deque<String> recent = history.getOrDefault(player, new ArrayDeque<>());
		Map<String, Long> seen = lastSeen.getOrDefault(player, Map.of());
		List<String> blocked = new ArrayList<>(recent).subList(0, Math.min(historySize, recent.size()));
		List<Candidate> allowed = new ArrayList<>();
		double total = 0;
		for (Candidate c : candidates) {
			if (c.weight() <= 0 || excluded.contains(c.id()) || blocked.contains(c.id()) || c.id().equals(lastGlobal)) continue;
			Long when = seen.get(c.id());
			if (when != null && now - when < sameEventCooldown) continue;
			allowed.add(c);
			total += c.weight();
		}
		if (allowed.isEmpty()) return null;
		double roll = random.nextDouble() * total;
		for (Candidate c : allowed) {
			roll -= c.weight();
			if (roll < 0) return c.id();
		}
		return allowed.get(allowed.size() - 1).id();
	}

	/** Вызывается только когда событие действительно началось. */
	public void remember(UUID player, String id, long now) {
		Deque<String> recent = history.computeIfAbsent(player, k -> new ArrayDeque<>());
		recent.addFirst(id);
		while (recent.size() > 50) recent.removeLast();
		lastSeen.computeIfAbsent(player, k -> new HashMap<>()).put(id, now);
		lastGlobal = id;
	}

	public void clear() {
		history.clear();
		lastSeen.clear();
		lastGlobal = null;
	}
}
