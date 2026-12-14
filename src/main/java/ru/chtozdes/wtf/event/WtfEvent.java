package ru.chtozdes.wtf.event;

import net.minecraft.server.level.ServerPlayer;

import java.util.function.Predicate;

/**
 * Случайное событие. start возвращает false, если сейчас нечего делать
 * (например, рядом нет овец) — тогда выбирается другое.
 */
public record WtfEvent(String id, double defaultWeight, Kind kind, Predicate<ServerPlayer> start) {
	public enum Kind {
		NORMAL, PRANK, BOSS, RENAME, SWAP
	}
}
