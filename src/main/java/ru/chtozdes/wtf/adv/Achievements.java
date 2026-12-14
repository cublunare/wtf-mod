package ru.chtozdes.wtf.adv;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;
import ru.chtozdes.wtf.WtfMod;

/** Достижения выдаются из кода: у каждого в JSON один «невозможный» критерий done. */
public final class Achievements {
	private Achievements() {
	}

	public static void grant(ServerPlayer player, String name) {
		AdvancementHolder holder = player.level().getServer().getAdvancements().get(WtfMod.id(name));
		if (holder != null) {
			player.getAdvancements().award(holder, "done");
		}
	}
}
