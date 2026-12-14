package ru.chtozdes.wtf.event;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import ru.chtozdes.wtf.WtfMod;

import java.util.UUID;
import java.util.function.BiPredicate;

/** Обёртки над планировщиком для эффектов, привязанных к игроку. */
public final class Effects {
	private Effects() {
	}

	/**
	 * Эффект вокруг игрока. Заканчивается сам, если игрок вышел, умер или сменил измерение.
	 * tick получает «свежий» объект игрока и возраст эффекта в тиках.
	 */
	public static boolean forPlayer(String name, ServerPlayer player, int duration,
			BiPredicate<ServerPlayer, Integer> tick, Runnable end) {
		MinecraftServer server = player.level().getServer();
		UUID id = player.getUUID();
		var level = player.level();
		return WtfMod.SCHEDULER.start(name + ":" + id, duration, age -> {
			ServerPlayer live = server.getPlayerList().getPlayer(id);
			return live != null && live.isAlive() && live.level() == level && tick.test(live, age);
		}, end);
	}
}
