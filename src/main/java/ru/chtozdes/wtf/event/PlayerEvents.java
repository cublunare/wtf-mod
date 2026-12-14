package ru.chtozdes.wtf.event;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import ru.chtozdes.wtf.WtfMod;
import ru.chtozdes.wtf.util.Fx;

import java.util.List;

public final class PlayerEvents {
	private PlayerEvents() {
	}

	static boolean fakeAchievement(ServerPlayer player) {
		player.level().getServer().getPlayerList().broadcastSystemMessage(
				Component.translatable("wtf.fake.format", player.getDisplayName(), Fx.line("wtf.fake", 12)), false);
		Fx.sound(player, "entity.player.levelup", 0.7F, 0.6F);
		return true;
	}

	static boolean narrator(ServerPlayer player) {
		boolean started = Effects.forPlayer("narrator", player, 60 * 20, (target, age) -> {
			if (age % 160 == 40) {
				String mood = target.isInWater() ? "water"
						: target.getHealth() <= 8 ? "hurt"
						: target.isShiftKeyDown() ? "sneak"
						: target.isSprinting() ? "run"
						: !target.getMainHandItem().isEmpty() ? "item"
						: "idle";
				Fx.say(target, Component.translatable("wtf.narrator.format", Fx.line("wtf.narrator." + mood, 3)));
			}
			return true;
		}, () -> Fx.say(player, Component.translatable("wtf.narrator.end")));
		if (started) Fx.say(player, Component.translatable("wtf.narrator.start"));
		return started;
	}

	static boolean lowGravity(ServerPlayer player) {
		if (player.getAbilities().flying) return false;
		player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 25 * 20, 0));
		player.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 20 * 20, 2));
		Fx.say(player, Component.translatable("wtf.gravity"));
		return true;
	}

	static boolean sizeChange(ServerPlayer player) {
		ServerLevel level = player.level();
		AttributeInstance scale = player.getAttribute(Attributes.SCALE);
		if (scale == null || player.isPassenger()) return false;
		// Расти можно только там, где есть куда.
		boolean roomy = level.noCollision(player, player.getBoundingBox().expandTowards(0, 1.6, 0).inflate(0.3, 0, 0.3));
		boolean giant = roomy && Fx.random(2) == 0;
		var modifierId = WtfMod.id("size");
		boolean started = Effects.forPlayer("size", player, 30 * 20, (target, age) -> true, () -> {
			// Игрока ищем заново: после смерти это уже другой объект.
			ServerPlayer live = player.level().getServer().getPlayerList().getPlayer(player.getUUID());
			AttributeInstance current = live == null ? null : live.getAttribute(Attributes.SCALE);
			if (current != null) current.removeModifier(modifierId);
			scale.removeModifier(modifierId);
		});
		if (!started) return false;
		scale.addOrUpdateTransientModifier(new AttributeModifier(modifierId, giant ? 0.8 : -0.6, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
		Fx.title(player, Component.translatable(giant ? "wtf.size.big" : "wtf.size.small"), Component.translatable("wtf.size.subtitle"));
		Fx.sound(player, "entity.puffer_fish.blow_up", 1.0F, giant ? 0.6F : 1.8F);
		return true;
	}

	/** Шипение крипера за спиной, которое слышит только жертва. */
	public static void hissBehind(ServerPlayer victim) {
		Vec3 behind = victim.position().subtract(victim.getLookAngle().multiply(1, 0, 1).normalize().scale(2.5));
		Fx.privateSound(victim, behind.x, behind.y + 1, behind.z, "entity.creeper.primed", 1.0F, 1.0F);
	}

	static boolean fakeCreeper(ServerPlayer player) {
		if (player.isCreative()) return false;
		boolean started = Effects.forPlayer("fake_creeper", player, 61, (target, age) -> {
			if (age == 50) Fx.actionBar(target, Fx.line("wtf.hiss", 4));
			return true;
		}, () -> {
		});
		if (started) hissBehind(player);
		return started;
	}

	private static boolean safeToSwap(ServerPlayer p) {
		return EventDirector.isFairGame(p) && p.onGround() && !p.isPassenger() && !p.isSleeping()
				&& !p.isInLava() && !p.isOnFire() && !p.isInWater();
	}

	static boolean swapPlaces(ServerPlayer player) {
		if (!safeToSwap(player)) return false;
		List<ServerPlayer> others = player.level().getPlayers(p -> p != player && safeToSwap(p));
		if (others.isEmpty()) return false;
		ServerPlayer other = others.get(Fx.random(others.size()));
		Vec3 first = player.position();
		Vec3 second = other.position();
		player.teleportTo(second.x, second.y, second.z);
		other.teleportTo(first.x, first.y, first.z);
		for (ServerPlayer p : List.of(player, other)) {
			Fx.say(p, Component.translatable("wtf.swap", (p == player ? other : player).getDisplayName()));
			Fx.sound(p, "entity.enderman.teleport", 1.0F, 1.3F);
			Fx.particles(p, ParticleTypes.END_ROD, 20, 0.4);
		}
		return true;
	}
}
