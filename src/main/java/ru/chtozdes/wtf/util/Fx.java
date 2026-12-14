package ru.chtozdes.wtf.util;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** Звуки, частицы, сообщения и поиск окружающих. */
public final class Fx {
	private Fx() {
	}

	public static int random(int bound) {
		return ThreadLocalRandom.current().nextInt(bound);
	}

	/** Случайный ключ перевода вида prefix.0 … prefix.(count-1). */
	public static MutableComponent line(String prefix, int count, Object... args) {
		return Component.translatable(prefix + "." + random(count), args);
	}

	private static SoundEvent sound(String vanillaId) {
		return SoundEvent.createVariableRangeEvent(Identifier.withDefaultNamespace(vanillaId));
	}

	/** Звук слышат все рядом. */
	public static void sound(ServerLevel level, double x, double y, double z, String vanillaId, float volume, float pitch) {
		level.playSound((Entity) null, x, y, z, sound(vanillaId), SoundSource.NEUTRAL, volume, pitch);
	}

	public static void sound(Entity at, String vanillaId, float volume, float pitch) {
		sound((ServerLevel) at.level(), at.getX(), at.getY(), at.getZ(), vanillaId, volume, pitch);
	}

	/** Звук слышит только один игрок. */
	public static void privateSound(ServerPlayer player, double x, double y, double z, String vanillaId, float volume, float pitch) {
		player.connection.send(new ClientboundSoundPacket(Holder.direct(sound(vanillaId)), SoundSource.HOSTILE,
				x, y, z, volume, pitch, ThreadLocalRandom.current().nextLong()));
	}

	public static void particles(Entity at, ParticleOptions type, int count, double spread) {
		((ServerLevel) at.level()).sendParticles(type, at.getX(), at.getY() + at.getBbHeight(), at.getZ(), count, spread, spread, spread, 0.02);
	}

	public static void say(ServerPlayer player, Component message) {
		player.sendSystemMessage(Component.translatable("wtf.prefix").withStyle(ChatFormatting.LIGHT_PURPLE).append(" ")
				.append(message.copy().withStyle(ChatFormatting.WHITE)));
	}

	public static void actionBar(ServerPlayer player, Component message) {
		player.displayClientMessage(message, true);
	}

	public static void title(ServerPlayer player, Component title, Component subtitle) {
		player.connection.send(new ClientboundSetTitlesAnimationPacket(5, 50, 15));
		player.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
		player.connection.send(new ClientboundSetTitleTextPacket(title));
	}

	public static List<Mob> mobsNear(ServerPlayer player, double radius) {
		return nearby(player, Mob.class, radius);
	}

	public static <T extends Entity> List<T> nearby(ServerPlayer player, Class<T> type, double radius) {
		return player.level().getEntitiesOfClass(type, player.getBoundingBox().inflate(radius), e -> e.isAlive());
	}

	public static void stareAt(Mob mob, Entity target) {
		mob.getLookControl().setLookAt(target, 60.0F, 60.0F);
	}

	/** Отдаёт предмет в инвентарь, а если места нет — роняет рядом. */
	public static void give(ServerPlayer player, ItemStack stack) {
		player.getInventory().placeItemBackInInventory(stack);
	}
}
