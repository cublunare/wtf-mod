package ru.chtozdes.wtf.event;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import ru.chtozdes.wtf.util.Fx;

/**
 * Временно переименовывает предметы. Метка со сроком лежит прямо на предмете, поэтому
 * имя вернётся даже после перезахода или если предмет пролежал в сундуке.
 * Предметы с настоящим именем (из наковальни) не трогаются.
 */
public final class ItemRenamer {
	private static final String KEY = "wtf_rename_until";
	private static final int NAMES = 24;

	private ItemRenamer() {
	}

	private static long now(MinecraftServer server) {
		return server.overworld().getGameTime();
	}

	public static boolean rename(ServerPlayer player, int durationTicks) {
		long until = now(player.level().getServer()) + durationTicks;
		int renamed = 0;
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			ItemStack stack = player.getInventory().getItem(i);
			if (stack.isEmpty() || stack.has(DataComponents.CUSTOM_NAME)) continue;
			CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putLong(KEY, until));
			stack.set(DataComponents.CUSTOM_NAME, Component.translatable("wtf.rename." + Fx.random(NAMES)));
			renamed++;
		}
		return renamed > 0;
	}

	public static void sweep(MinecraftServer server) {
		if (server.getTickCount() % 20 != 0) return;
		long now = now(server);
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
				restore(player.getInventory().getItem(i), now);
			}
			// Открытый сундук и предмет на курсоре.
			for (Slot slot : player.containerMenu.slots) {
				restore(slot.getItem(), now);
			}
			restore(player.containerMenu.getCarried(), now);
		}
	}

	private static void restore(ItemStack stack, long now) {
		if (stack.isEmpty()) return;
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		if (data == null) return;
		CompoundTag tag = data.copyTag();
		if (!tag.contains(KEY) || tag.getLongOr(KEY, 0L) > now) return;
		tag.remove(KEY);
		stack.remove(DataComponents.CUSTOM_NAME);
		if (tag.isEmpty()) stack.remove(DataComponents.CUSTOM_DATA);
		else stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
	}
}
