package ru.chtozdes.wtf.event;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import ru.chtozdes.wtf.WtfMod;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Страховка на случай выгрузки чанка или падения сервера: временные мобы и шляпы
 * помечены постоянной меткой и убираются при следующей загрузке, если эффект уже не идёт.
 */
public final class TempEntities {
	private static AttachmentType<Boolean> temporary;
	private static AttachmentType<Boolean> hat;
	private static final Set<UUID> ACTIVE = new HashSet<>();
	private static final List<Entity> STALE = new ArrayList<>();

	private TempEntities() {
	}

	public static void register() {
		temporary = AttachmentRegistry.createPersistent(WtfMod.id("temporary"), Codec.BOOL);
		hat = AttachmentRegistry.createPersistent(WtfMod.id("hat"), Codec.BOOL);
	}

	/** Вызывать ДО добавления в мир. */
	public static void markTemporary(Entity entity) {
		entity.setAttached(temporary, true);
		ACTIVE.add(entity.getUUID());
	}

	public static void remove(Entity entity) {
		ACTIVE.remove(entity.getUUID());
		if (!entity.isRemoved()) entity.discard();
	}

	public static void putHat(Mob mob, ItemStack stack) {
		mob.setAttached(hat, true);
		ACTIVE.add(mob.getUUID());
		mob.setItemSlot(EquipmentSlot.HEAD, stack);
		mob.setDropChance(EquipmentSlot.HEAD, 0.0F);
	}

	public static void removeHat(Mob mob) {
		mob.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
		mob.removeAttached(hat);
		ACTIVE.remove(mob.getUUID());
	}

	public static void onLoad(Entity entity) {
		if (!ACTIVE.contains(entity.getUUID()) && (entity.hasAttached(temporary) || entity.hasAttached(hat))) {
			STALE.add(entity);
		}
	}

	public static void tick() {
		if (STALE.isEmpty()) return;
		for (Entity entity : new ArrayList<>(STALE)) {
			if (entity.hasAttached(temporary)) entity.discard();
			else if (entity instanceof Mob mob) removeHat(mob);
		}
		STALE.clear();
	}

	public static void reset() {
		ACTIVE.clear();
		STALE.clear();
	}
}
