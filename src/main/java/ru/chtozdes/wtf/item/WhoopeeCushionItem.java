package ru.chtozdes.wtf.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import ru.chtozdes.wtf.WtfMod;
import ru.chtozdes.wtf.adv.Achievements;
import ru.chtozdes.wtf.event.Effects;
import ru.chtozdes.wtf.event.EventDirector;
import ru.chtozdes.wtf.util.Fx;

/** Подкладывается игроку и срабатывает, когда он присядет. */
public class WhoopeeCushionItem extends Item {
	public WhoopeeCushionItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult interactLivingEntity(ItemStack stack, Player user, LivingEntity target, InteractionHand hand) {
		if (!(user instanceof ServerPlayer prankster)) return InteractionResult.SUCCESS;
		if (target instanceof ServerPlayer victim) {
			if (!WtfMod.config().allowPranks || !EventDirector.isFairGame(victim)) {
				Fx.actionBar(prankster, Component.translatable("wtf.prank.refused"));
				return InteractionResult.SUCCESS;
			}
			boolean[] sat = {false};
			boolean placed = Effects.forPlayer("cushion", victim, 60 * 20, (live, age) -> {
				// Две секунды форы, чтобы шутника не вычислили сразу.
				if (age > 40 && live.isShiftKeyDown()) {
					sat[0] = true;
					return false;
				}
				return true;
			}, () -> {
				if (!sat[0]) return;
				Fx.sound(victim, "entity.puffer_fish.blow_out", 2.0F, 0.5F);
				Fx.particles(victim, ParticleTypes.CLOUD, 12, 0.2);
				victim.level().getServer().getPlayerList().broadcastSystemMessage(
						Component.translatable("wtf.cushion.boom", victim.getDisplayName()), false);
			});
			if (!placed) return InteractionResult.SUCCESS;
			Achievements.grant(prankster, "prank");
		} else {
			Fx.sound(target, "entity.puffer_fish.blow_out", 1.5F, 0.6F);
			Fx.particles(target, ParticleTypes.CLOUD, 8, 0.2);
		}
		Fx.actionBar(prankster, Component.translatable("wtf.cushion.placed", target.getDisplayName()));
		prankster.getCooldowns().addCooldown(stack, 20 * 20);
		return InteractionResult.SUCCESS;
	}
}
