package ru.chtozdes.wtf.event;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import ru.chtozdes.wtf.item.ModItems;
import ru.chtozdes.wtf.util.Fx;

import java.util.ArrayList;
import java.util.List;

final class WorldEvents {
	private WorldEvents() {
	}

	static boolean itemRename(ServerPlayer player) {
		if (!ItemRenamer.rename(player, 60 * 20)) return false;
		Fx.say(player, Component.translatable("wtf.rename.start"));
		Fx.sound(player, "block.note_block.didgeridoo", 1.0F, 1.4F);
		return true;
	}

	static boolean treeSounds(ServerPlayer player) {
		ServerLevel level = player.level();
		BlockPos tree = null;
		for (int i = 0; i < 400 && tree == null; i++) {
			BlockPos pos = player.blockPosition().offset(Fx.random(25) - 12, Fx.random(8) - 1, Fx.random(25) - 12);
			if (level.isLoaded(pos) && level.getBlockState(pos).is(BlockTags.LOGS)) tree = pos;
		}
		if (tree == null) return false;
		BlockPos source = tree;
		String[] noises = {"entity.villager.ambient", "entity.cow.ambient", "entity.ghast.ambient", "entity.player.burp",
				"entity.cat.purr", "block.wooden_door.open", "entity.donkey.ambient"};
		return Effects.forPlayer("trees", player, 15 * 20, (target, age) -> {
			if (age % 45 == 0) {
				Fx.sound(level, source.getX() + 0.5, source.getY() + 0.5, source.getZ() + 0.5,
						noises[Fx.random(noises.length)], 1.2F, 0.6F + Fx.random(9) * 0.1F);
				level.sendParticles(ParticleTypes.NOTE, source.getX() + 0.5, source.getY() + 1.2, source.getZ() + 0.5, 4, 0.6, 0.3, 0.6, 1);
			}
			if (age == 100) Fx.actionBar(target, Fx.line("wtf.trees", 5));
			return true;
		}, () -> {
		});
	}

	static boolean chickenRain(ServerPlayer player) {
		ServerLevel level = player.level();
		if (!level.canSeeSky(player.blockPosition().above())) return false;
		List<Chicken> flock = new ArrayList<>();
		boolean started = Effects.forPlayer("chicken_rain", player, 30 * 20, (target, age) -> true, () ->
				flock.forEach(chicken -> {
					if (chicken.isAlive()) Fx.particles(chicken, ParticleTypes.POOF, 6, 0.3);
					TempEntities.remove(chicken);
				}));
		if (!started) return false;
		for (int i = 0; i < 12; i++) {
			BlockPos pos = player.blockPosition().offset(Fx.random(11) - 5, 9 + Fx.random(5), Fx.random(11) - 5);
			if (!level.isLoaded(pos) || !level.isEmptyBlock(pos)) continue;
			Chicken chicken = EntityType.CHICKEN.create(level, EntitySpawnReason.EVENT);
			if (chicken == null) continue;
			chicken.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, Fx.random(360), 0);
			TempEntities.markTemporary(chicken);
			level.addFreshEntity(chicken);
			flock.add(chicken);
		}
		Fx.say(player, Component.translatable("wtf.rain"));
		return true;
	}

	static boolean parcel(ServerPlayer player) {
		ServerLevel level = player.level();
		if (!level.canSeeSky(player.blockPosition().above())) return false;
		Item[] contents = {Items.DIRT, Items.STICK, Items.PAPER, Items.BONE, Items.COOKIE, Items.FLOWER_POT, Items.DEAD_BUSH, Items.GOLD_NUGGET};
		ItemStack stack = new ItemStack(Fx.random(20) == 0 ? ModItems.LEGENDARY_STONE : contents[Fx.random(contents.length)]);
		ItemEntity drop = new ItemEntity(level, player.getX() + Fx.random(5) - 2, player.getY() + 8, player.getZ() + Fx.random(5) - 2, stack);
		drop.setGlowingTag(true);
		drop.setCustomName(Component.translatable("wtf.parcel.label"));
		drop.setCustomNameVisible(true);
		level.addFreshEntity(drop);
		Fx.say(player, Fx.line("wtf.parcel", 4));
		Fx.sound(player, "block.bell.use", 1.0F, 1.5F);
		return true;
	}
}
