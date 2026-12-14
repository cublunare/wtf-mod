package ru.chtozdes.wtf.event;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import ru.chtozdes.wtf.util.Fx;
import ru.chtozdes.wtf.util.Spots;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class MobEvents {
	private MobEvents() {
	}

	static boolean sheepStare(ServerPlayer player) {
		List<Sheep> flock = Fx.nearby(player, Sheep.class, 24);
		if (flock.size() < 2) return false;
		boolean started = Effects.forPlayer("sheep_stare", player, 20 * 20, (target, age) -> {
			for (Sheep sheep : flock) {
				if (!sheep.isAlive()) continue;
				sheep.getNavigation().stop();
				Fx.stareAt(sheep, target);
			}
			if (age % 100 == 60) Fx.actionBar(target, Fx.line("wtf.sheep.hint", 4));
			return true;
		}, () -> {
		});
		if (started) {
			Fx.sound(flock.get(0), "entity.sheep.ambient", 1.5F, 0.5F);
			Fx.say(player, Component.translatable("wtf.sheep.start", flock.size()));
		}
		return started;
	}

	static boolean cowStalker(ServerPlayer player) {
		List<Cow> cows = Fx.nearby(player, Cow.class, 24);
		if (cows.isEmpty()) return false;
		Cow cow = cows.get(Fx.random(cows.size()));
		boolean started = Effects.forPlayer("cow_stalker", player, 45 * 20, (target, age) -> {
			if (!cow.isAlive()) return false;
			Fx.stareAt(cow, target);
			if (age % 10 == 0) {
				if (cow.distanceToSqr(target) > 9) cow.getNavigation().moveTo(target, 1.1);
				else cow.getNavigation().stop();
			}
			if (age % 200 == 150) Fx.actionBar(target, Fx.line("wtf.cow.hint", 5));
			return true;
		}, () -> {
			if (cow.isAlive()) Fx.particles(cow, ParticleTypes.HEART, 3, 0.3);
		});
		if (started) Fx.say(player, Fx.line("wtf.cow.start", 3));
		return started;
	}

	static boolean cowardCreeper(ServerPlayer player) {
		ServerLevel level = player.level();
		List<Creeper> found = Fx.nearby(player, Creeper.class, 24);
		Creeper creeper;
		boolean summoned = false;
		if (!found.isEmpty()) {
			creeper = found.get(0);
		} else {
			if (level.getDifficulty() == Difficulty.PEACEFUL) return false;
			BlockPos spot = Spots.floorNear(player, 5, 9);
			if (spot == null) return false;
			creeper = EntityType.CREEPER.create(level, EntitySpawnReason.EVENT);
			if (creeper == null) return false;
			creeper.snapTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 0, 0);
			TempEntities.markTemporary(creeper);
			level.addFreshEntity(creeper);
			summoned = true;
		}
		boolean temporary = summoned;
		boolean started = Effects.forPlayer("coward_creeper", player, 15 * 20, (target, age) -> {
			if (!creeper.isAlive()) return false;
			creeper.setSwellDir(-1);
			creeper.setTarget(null);
			if (age % 10 == 0) {
				Vec3 away = creeper.position().subtract(target.position()).multiply(1, 0, 1).normalize().scale(10);
				creeper.getNavigation().moveTo(creeper.getX() + away.x, creeper.getY(), creeper.getZ() + away.z, 1.6);
				Fx.particles(creeper, ParticleTypes.CLOUD, 3, 0.2);
			}
			if (age == 20 || age == 140) Fx.say(target, Fx.line("wtf.creeper.scream", 4));
			return true;
		}, () -> {
			if (temporary) {
				Fx.particles(creeper, ParticleTypes.POOF, 20, 0.5);
				TempEntities.remove(creeper);
			}
		});
		if (started) Fx.sound(creeper, "entity.creeper.hurt", 1.0F, 1.8F);
		else if (temporary) TempEntities.remove(creeper);
		return started;
	}

	static boolean animalDisco(ServerPlayer player) {
		List<Animal> animals = Fx.nearby(player, Animal.class, 16);
		if (animals.size() < 3) return false;
		boolean started = Effects.forPlayer("disco", player, 15 * 20, (target, age) -> {
			for (int i = 0; i < animals.size(); i++) {
				Animal animal = animals.get(i);
				if (!animal.isAlive()) continue;
				animal.getNavigation().stop();
				Fx.stareAt(animal, target);
				if ((age + i * 3) % 16 == 0) {
					if (animal.onGround()) animal.push(0, 0.35, 0);
					Fx.particles(animal, ParticleTypes.NOTE, 1, 0.3);
				}
			}
			if (age % 8 == 0) {
				Fx.sound(target, "block.note_block.banjo", 0.7F, 0.7F + Fx.random(8) * 0.1F);
			}
			return true;
		}, () -> Fx.say(player, Component.translatable("wtf.disco.end")));
		if (started) Fx.title(player, Component.translatable("wtf.disco.title"), Component.translatable("wtf.disco.subtitle"));
		return started;
	}

	static boolean hatFashion(ServerPlayer player) {
		List<Mob> models = new ArrayList<>(Fx.mobsNear(player, 24));
		// Только те, на ком предмет на голове действительно виден.
		models.removeIf(m -> !(m instanceof Zombie || m instanceof AbstractSkeleton || m instanceof Villager)
				|| !m.getItemBySlot(EquipmentSlot.HEAD).isEmpty());
		if (models.isEmpty()) return false;
		Item[] hats = {Items.CARVED_PUMPKIN, Items.FLOWER_POT, Items.CAKE, Items.BUCKET, Items.DANDELION};
		Map<Mob, Item> worn = new LinkedHashMap<>();
		boolean started = Effects.forPlayer("hats", player, 60 * 20, (target, age) -> true, () ->
				worn.forEach((mob, hat) -> {
					if (mob.getItemBySlot(EquipmentSlot.HEAD).is(hat)) TempEntities.removeHat(mob);
				}));
		if (!started) return false;
		for (Mob mob : models) {
			Item hat = hats[Fx.random(hats.length)];
			TempEntities.putHat(mob, new ItemStack(hat));
			worn.put(mob, hat);
			Fx.particles(mob, ParticleTypes.HAPPY_VILLAGER, 8, 0.3);
		}
		Fx.say(player, Component.translatable("wtf.hats.start"));
		return true;
	}

	static boolean villagerGossip(ServerPlayer player) {
		List<Villager> villagers = Fx.nearby(player, Villager.class, 16);
		if (villagers.isEmpty()) return false;
		return Effects.forPlayer("gossip", player, 16 * 20, (target, age) -> {
			for (Villager villager : villagers) {
				if (villager.isAlive()) Fx.stareAt(villager, target);
			}
			if (age % 80 == 0) {
				Villager speaker = villagers.get(Fx.random(villagers.size()));
				if (speaker.isAlive()) {
					Fx.sound(speaker, "entity.villager.ambient", 1.0F, 1.0F);
					Fx.say(target, Component.translatable("wtf.gossip.format", Fx.line("wtf.gossip", 10, target.getDisplayName())));
				}
			}
			return true;
		}, () -> {
		});
	}
}
