package ru.chtozdes.wtf.event;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import ru.chtozdes.wtf.WtfMod;
import ru.chtozdes.wtf.adv.Achievements;
import ru.chtozdes.wtf.item.ModItems;
import ru.chtozdes.wtf.util.Fx;
import ru.chtozdes.wtf.util.Spots;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Курица, ставшая временным боссом. Никого не убивает: при малом здоровье только унижает. */
public final class ChickenBoss {
	private static final String KEY = "chicken_boss";
	private static Chicken current;

	private ChickenBoss() {
	}

	public static boolean start(ServerPlayer player) {
		if (WtfMod.SCHEDULER.isRunning(KEY)) return false;
		ServerLevel level = player.level();
		BlockPos spot = Spots.floorNear(player, 5, 10);
		// Боссу нужна высота, иначе он задохнётся в потолке.
		if (spot == null || !level.isEmptyBlock(spot.above(2))) return false;
		Chicken chicken = EntityType.CHICKEN.create(level, EntitySpawnReason.EVENT);
		if (chicken == null) return false;
		chicken.snapTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 0, 0);
		modify(chicken.getAttribute(Attributes.SCALE), 2.5);
		modify(chicken.getAttribute(Attributes.MAX_HEALTH), 56);
		chicken.setHealth(chicken.getMaxHealth());
		chicken.setCustomName(Component.translatable("wtf.boss.name"));
		chicken.setCustomNameVisible(true);
		TempEntities.markTemporary(chicken);
		if (!level.addFreshEntity(chicken)) return false;
		current = chicken;

		ServerBossEvent bar = new ServerBossEvent(Component.translatable("wtf.boss.name"),
				BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_10);
		WtfMod.SCHEDULER.start(KEY, 90 * 20, age -> {
			if (!chicken.isAlive()) return false;
			bar.setProgress(Math.max(0.0F, chicken.getHealth() / chicken.getMaxHealth()));
			List<ServerPlayer> audience = level.getPlayers(p -> p.distanceToSqr(chicken) < 48 * 48);
			for (ServerPlayer old : new ArrayList<>(bar.getPlayers())) {
				if (!audience.contains(old)) bar.removePlayer(old);
			}
			audience.forEach(bar::addPlayer);
			attack(level, chicken, age);
			return true;
		}, () -> {
			bar.removeAllPlayers();
			if (chicken.isAlive()) {
				for (ServerPlayer watcher : level.getPlayers(p -> p.distanceToSqr(chicken) < 48 * 48)) {
					Fx.say(watcher, Component.translatable("wtf.boss.leave"));
				}
				Fx.particles(chicken, ParticleTypes.POOF, 40, 0.8);
				TempEntities.remove(chicken);
			}
			current = null;
		});
		for (ServerPlayer watcher : level.getPlayers(p -> p.distanceToSqr(chicken) < 48 * 48)) {
			Fx.title(watcher, Component.translatable("wtf.boss.title"), Component.translatable("wtf.boss.subtitle"));
		}
		Fx.sound(chicken, "entity.ender_dragon.growl", 0.8F, 1.8F);
		return true;
	}

	private static void modify(AttributeInstance attribute, double amount) {
		if (attribute != null) {
			attribute.addTransientModifier(new AttributeModifier(WtfMod.id("boss"), amount, AttributeModifier.Operation.ADD_VALUE));
		}
	}

	private static void attack(ServerLevel level, Chicken chicken, int age) {
		ServerPlayer target = level.getPlayers(p -> EventDirector.isFairGame(p) && !p.isCreative() && p.distanceToSqr(chicken) < 32 * 32)
				.stream().min(Comparator.comparingDouble(p -> p.distanceToSqr(chicken))).orElse(null);
		if (target == null) return;
		Fx.stareAt(chicken, target);
		if (age % 10 == 0) chicken.getNavigation().moveTo(target, 1.6);
		if (age % 25 == 0 && chicken.distanceToSqr(target) < 7) {
			if (target.getHealth() > 6) {
				target.hurtServer(level, level.damageSources().mobAttack(chicken), 2.0F);
			}
			Vec3 away = target.position().subtract(chicken.position()).multiply(1, 0, 1).normalize();
			target.push(away.x * 0.8, 0.45, away.z * 0.8);
			target.connection.send(new ClientboundSetEntityMotionPacket(target));
			Fx.sound(chicken, "entity.chicken.hurt", 1.5F, 0.6F);
		}
		if (age % 160 == 80) {
			Fx.sound(chicken, "entity.chicken.ambient", 2.0F, 0.5F);
			Fx.say(target, Fx.line("wtf.boss.taunt", 5));
		}
	}

	static void register() {
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (entity != current) return;
			ServerLevel level = (ServerLevel) entity.level();
			entity.spawnAtLocation(level, new ItemStack(ModItems.BOSS_FEATHER));
			for (ServerPlayer player : level.getPlayers(p -> p.distanceToSqr(entity) < 32 * 32 || p == source.getEntity())) {
				Achievements.grant(player, "boss");
				Fx.say(player, Component.translatable("wtf.boss.defeated"));
				Fx.sound(player, "ui.toast.challenge_complete", 0.8F, 1.2F);
			}
		});
	}
}
