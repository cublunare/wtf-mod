package ru.chtozdes.wtf.event;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import ru.chtozdes.wtf.adv.Achievements;
import ru.chtozdes.wtf.item.ModItems;
import ru.chtozdes.wtf.util.Fx;
import ru.chtozdes.wtf.util.Spots;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Зомби, который не хочет вас есть. Он хочет вам кое-что продать. */
final class TraderZombie {
	private static final Set<UUID> TRADERS = new HashSet<>();

	private TraderZombie() {
	}

	static boolean start(ServerPlayer player) {
		ServerLevel level = player.level();
		if (level.getDifficulty() == Difficulty.PEACEFUL) return false;
		List<Zombie> found = Fx.nearby(player, Zombie.class, 24);
		found.removeIf(z -> TRADERS.contains(z.getUUID()) || z.hasCustomName());
		Zombie zombie;
		boolean summoned = false;
		if (!found.isEmpty()) {
			zombie = found.get(0);
		} else {
			BlockPos spot = Spots.floorNear(player, 5, 9);
			if (spot == null) return false;
			zombie = EntityType.ZOMBIE.create(level, EntitySpawnReason.EVENT);
			if (zombie == null) return false;
			zombie.snapTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 0, 0);
			TempEntities.markTemporary(zombie);
			level.addFreshEntity(zombie);
			summoned = true;
		}
		boolean temporary = summoned;
		boolean started = Effects.forPlayer("trader", player, 60 * 20, (target, age) -> {
			if (!zombie.isAlive() || !TRADERS.contains(zombie.getUUID())) return false;
			zombie.setTarget(null);
			Fx.stareAt(zombie, target);
			if (age % 10 == 0) {
				if (zombie.distanceToSqr(target) > 6) zombie.getNavigation().moveTo(target, 1.0);
				else zombie.getNavigation().stop();
			}
			if (age % 200 == 40) Fx.say(target, Component.translatable("wtf.trader.format", Fx.line("wtf.trader.pitch", 6)));
			return true;
		}, () -> {
			TRADERS.remove(zombie.getUUID());
			zombie.setCustomName(null);
			zombie.setCustomNameVisible(false);
			if (temporary) {
				Fx.particles(zombie, ParticleTypes.POOF, 20, 0.5);
				TempEntities.remove(zombie);
			}
		});
		if (!started) {
			if (temporary) TempEntities.remove(zombie);
			return false;
		}
		TRADERS.add(zombie.getUUID());
		zombie.setCustomName(Component.translatable("wtf.trader.name"));
		zombie.setCustomNameVisible(true);
		zombie.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60 * 20));
		return true;
	}

	static void register() {
		// Торговец не кусает клиентов.
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
				source.getEntity() == null || !TRADERS.contains(source.getEntity().getUUID()));
		// Ударили продавца — обиделся и закрыл лавку.
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, dealt, taken, blocked) -> {
			if (TRADERS.contains(entity.getUUID()) && source.getEntity() instanceof ServerPlayer player) {
				TRADERS.remove(entity.getUUID());
				Fx.say(player, Component.translatable("wtf.trader.offended"));
			}
		});
		UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
			if (!(player instanceof ServerPlayer buyer) || buyer.isSpectator() || hand != InteractionHand.MAIN_HAND
					|| !TRADERS.contains(entity.getUUID())) {
				return InteractionResult.PASS;
			}
			ItemStack money = buyer.getMainHandItem().is(Items.EMERALD) ? buyer.getMainHandItem() : buyer.getOffhandItem();
			if (!money.is(Items.EMERALD)) {
				Fx.say(buyer, Component.translatable("wtf.trader.price"));
				Fx.sound(entity, "entity.villager.no", 1.0F, 0.5F);
				return InteractionResult.SUCCESS;
			}
			money.shrink(1);
			Fx.give(buyer, goods());
			Fx.say(buyer, Component.translatable("wtf.trader.format", Fx.line("wtf.trader.sold", 5)));
			Fx.sound(entity, "entity.villager.yes", 1.0F, 0.5F);
			Achievements.grant(buyer, "trade");
			return InteractionResult.SUCCESS;
		});
	}

	private static ItemStack goods() {
		if (Fx.random(12) == 0) return new ItemStack(ModItems.LEGENDARY_STONE);
		Item[] junk = {Items.ROTTEN_FLESH, Items.DIRT, Items.STICK, Items.BOWL, Items.DEAD_BUSH, Items.BONE, Items.COOKIE, Items.IRON_NUGGET};
		return new ItemStack(junk[Fx.random(junk.length)], 1 + Fx.random(3));
	}
}
